package com.bank.workflow.businesstrip;

import com.bank.workflow.businesstrip.domain.BusinessTripStatus;
import com.bank.workflow.businesstrip.dto.BusinessTripDto;
import com.bank.workflow.businesstrip.dto.CreateBusinessTripRequest;
import com.bank.workflow.businesstrip.dto.TaskDto;
import com.bank.workflow.businesstrip.repository.BusinessTripRepository;
import com.bank.workflow.common.CurrentUser;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Kiểm thử luồng phê duyệt đi công tác đầu-cuối trên H2. */
@SpringBootTest
class BusinessTripWorkflowTest {

    private static final CurrentUser STAFF = new CurrentUser("nv001", "STAFF");
    private static final CurrentUser MANAGER = new CurrentUser("ql001", "MANAGER");
    private static final CurrentUser DIRECTOR = new CurrentUser("gd001", "DIRECTOR");

    @Autowired
    private BusinessTripService service;

    @Autowired
    private BusinessTripRepository repository;

    @Test
    void chiPhiNho_chiCanQuanLyDuyet_thiDuocDuyet() {
        BusinessTripDto trip = service.create(newRequest(5_000_000L), STAFF);
        assertThat(trip.status()).isEqualTo(BusinessTripStatus.PENDING);

        List<TaskDto> managerTasks = service.myTasks(MANAGER);
        assertThat(managerTasks).anyMatch(t -> trip.id().equals(t.businessTripId()));

        TaskDto task = managerTasks.stream()
                .filter(t -> trip.id().equals(t.businessTripId())).findFirst().orElseThrow();
        service.approve(task.taskId(), "OK đồng ý", MANAGER);

        assertThat(repository.findById(trip.id()).orElseThrow().getStatus())
                .isEqualTo(BusinessTripStatus.APPROVED);
    }

    @Test
    void chiPhiLon_canCaQuanLyVaGiamDocDuyet() {
        BusinessTripDto trip = service.create(newRequest(20_000_000L), STAFF);

        // Quản lý duyệt -> chuyển sang giám đốc
        TaskDto managerTask = taskForTrip(service.myTasks(MANAGER), trip.id());
        service.approve(managerTask.taskId(), "Quản lý đồng ý", MANAGER);
        assertThat(repository.findById(trip.id()).orElseThrow().getStatus())
                .isEqualTo(BusinessTripStatus.PENDING);

        // Giám đốc duyệt -> hoàn tất
        TaskDto directorTask = taskForTrip(service.myTasks(DIRECTOR), trip.id());
        service.approve(directorTask.taskId(), "Giám đốc đồng ý", DIRECTOR);
        assertThat(repository.findById(trip.id()).orElseThrow().getStatus())
                .isEqualTo(BusinessTripStatus.APPROVED);
    }

    @Test
    void quanLyTuChoi_thiDonBiTuChoi() {
        BusinessTripDto trip = service.create(newRequest(5_000_000L), STAFF);
        TaskDto managerTask = taskForTrip(service.myTasks(MANAGER), trip.id());
        service.reject(managerTask.taskId(), "Không đủ ngân sách", MANAGER);

        var rejected = repository.findById(trip.id()).orElseThrow();
        assertThat(rejected.getStatus()).isEqualTo(BusinessTripStatus.REJECTED);
        assertThat(rejected.getRejectReason()).isEqualTo("Không đủ ngân sách");
    }

    private TaskDto taskForTrip(List<TaskDto> tasks, Long tripId) {
        return tasks.stream().filter(t -> tripId.equals(t.businessTripId())).findFirst().orElseThrow();
    }

    private CreateBusinessTripRequest newRequest(long cost) {
        return new CreateBusinessTripRequest(
                "Nguyễn Văn A",
                "Hà Nội",
                "Khảo sát chi nhánh",
                LocalDate.now().plusDays(7),
                LocalDate.now().plusDays(10),
                cost);
    }
}
