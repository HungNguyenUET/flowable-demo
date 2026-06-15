package com.bank.workflow.businesstrip;

import com.bank.workflow.businesstrip.domain.BusinessTripRequest;
import com.bank.workflow.businesstrip.domain.BusinessTripStatus;
import com.bank.workflow.businesstrip.dto.*;
import com.bank.workflow.businesstrip.repository.BusinessTripRepository;
import com.bank.workflow.common.CurrentUser;
import com.bank.workflow.common.ResourceNotFoundException;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.identitylink.api.IdentityLink;
import org.flowable.identitylink.api.IdentityLinkType;
import org.flowable.task.api.Task;
import org.flowable.task.api.history.HistoricTaskInstance;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Nghiệp vụ trình & phê duyệt đi công tác, tích hợp Flowable engine. */
@Service
public class BusinessTripService {

    private final BusinessTripRepository repository;
    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final HistoryService historyService;

    public BusinessTripService(BusinessTripRepository repository,
                               RuntimeService runtimeService,
                               TaskService taskService,
                               HistoryService historyService) {
        this.repository = repository;
        this.runtimeService = runtimeService;
        this.taskService = taskService;
        this.historyService = historyService;
    }

    /** Tạo đơn đi công tác và khởi động quy trình phê duyệt. */
    @Transactional
    public BusinessTripDto create(CreateBusinessTripRequest req, CurrentUser user) {
        if (req.endDate().isBefore(req.startDate())) {
            throw new IllegalArgumentException("Ngày về không được trước ngày đi");
        }

        BusinessTripRequest trip = new BusinessTripRequest();
        trip.setRequesterId(user.userId());
        trip.setRequesterName(StringUtils.hasText(req.requesterName()) ? req.requesterName() : user.userId());
        trip.setDestination(req.destination());
        trip.setPurpose(req.purpose());
        trip.setStartDate(req.startDate());
        trip.setEndDate(req.endDate());
        trip.setEstimatedCost(req.estimatedCost());
        trip.setStatus(BusinessTripStatus.PENDING);
        trip = repository.save(trip);

        Map<String, Object> variables = new HashMap<>();
        variables.put(BusinessTripVariables.BUSINESS_TRIP_ID, trip.getId());
        variables.put(BusinessTripVariables.REQUESTER_ID, user.userId());
        variables.put(BusinessTripVariables.ESTIMATED_COST, req.estimatedCost());

        ProcessInstance pi = runtimeService.startProcessInstanceByKey(
                BusinessTripVariables.PROCESS_KEY, trip.getId().toString(), variables);
        trip.setProcessInstanceId(pi.getId());

        return BusinessTripDto.from(trip);
    }

    @Transactional(readOnly = true)
    public List<BusinessTripDto> list(BusinessTripStatus status, String requesterId) {
        List<BusinessTripRequest> result;
        boolean hasRequester = StringUtils.hasText(requesterId);
        if (status != null && hasRequester) {
            result = repository.findByRequesterIdAndStatusOrderByCreatedAtDesc(requesterId, status);
        } else if (status != null) {
            result = repository.findByStatusOrderByCreatedAtDesc(status);
        } else if (hasRequester) {
            result = repository.findByRequesterIdOrderByCreatedAtDesc(requesterId);
        } else {
            result = repository.findAll(org.springframework.data.domain.Sort.by(
                    org.springframework.data.domain.Sort.Direction.DESC, "createdAt"));
        }
        return result.stream().map(BusinessTripDto::from).toList();
    }

    @Transactional(readOnly = true)
    public BusinessTripDetailDto getDetail(Long id) {
        BusinessTripRequest trip = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn đi công tác " + id));

        List<TaskDto> currentTasks = List.of();
        List<ApprovalHistoryDto> history = List.of();
        if (StringUtils.hasText(trip.getProcessInstanceId())) {
            currentTasks = taskService.createTaskQuery()
                    .processInstanceId(trip.getProcessInstanceId())
                    .includeProcessVariables()
                    .orderByTaskCreateTime().asc()
                    .list().stream().map(this::toTaskDto).toList();
            history = buildHistory(trip.getProcessInstanceId());
        }
        return new BusinessTripDetailDto(BusinessTripDto.from(trip), currentTasks, history);
    }

    /** Danh sách task chờ duyệt của user hiện tại (theo vai trò = candidate group). */
    @Transactional(readOnly = true)
    public List<TaskDto> myTasks(CurrentUser user) {
        return taskService.createTaskQuery()
                .processDefinitionKey(BusinessTripVariables.PROCESS_KEY)
                .or()
                    .taskCandidateGroup(user.role())
                    .taskAssignee(user.userId())
                .endOr()
                .includeProcessVariables()
                .orderByTaskCreateTime().desc()
                .list().stream().map(this::toTaskDto).toList();
    }

    /** Phê duyệt một task. */
    @Transactional
    public void approve(String taskId, String comment, CurrentUser user) {
        completeDecision(taskId, true, comment, null, user);
    }

    /** Từ chối một task. */
    @Transactional
    public void reject(String taskId, String reason, CurrentUser user) {
        completeDecision(taskId, false, null, reason, user);
    }

    private void completeDecision(String taskId, boolean approved, String comment, String reason, CurrentUser user) {
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        if (task == null) {
            throw new ResourceNotFoundException("Không tìm thấy task " + taskId);
        }
        if (!canHandle(task, user)) {
            throw new IllegalStateException("Vai trò " + user.role() + " không có quyền duyệt task này");
        }

        // Ghi nhận người thao tác (assignee) để lưu vào lịch sử
        taskService.claim(taskId, user.userId());

        String note = approved ? comment : reason;
        if (StringUtils.hasText(note)) {
            taskService.addComment(taskId, task.getProcessInstanceId(), note);
        }

        Map<String, Object> variables = new HashMap<>();
        variables.put(BusinessTripVariables.APPROVED, approved);
        if (!approved) {
            variables.put(BusinessTripVariables.REJECT_REASON, StringUtils.hasText(reason) ? reason : "Không nêu lý do");
        }
        taskService.complete(taskId, variables);
    }

    /** User được xử lý task nếu là assignee hoặc vai trò khớp candidate group. */
    private boolean canHandle(Task task, CurrentUser user) {
        if (user.userId().equals(task.getAssignee())) {
            return true;
        }
        return taskService.getIdentityLinksForTask(task.getId()).stream()
                .filter(link -> IdentityLinkType.CANDIDATE.equals(link.getType()))
                .map(IdentityLink::getGroupId)
                .anyMatch(group -> group != null && group.equalsIgnoreCase(user.role()));
    }

    private List<ApprovalHistoryDto> buildHistory(String processInstanceId) {
        return historyService.createHistoricTaskInstanceQuery()
                .processInstanceId(processInstanceId)
                .finished()
                .orderByHistoricTaskInstanceEndTime().asc()
                .list().stream()
                .map(this::toHistoryDto)
                .collect(Collectors.toList());
    }

    private ApprovalHistoryDto toHistoryDto(HistoricTaskInstance t) {
        String comment = taskService.getTaskComments(t.getId()).stream()
                .map(org.flowable.engine.task.Comment::getFullMessage)
                .filter(StringUtils::hasText)
                .collect(Collectors.joining(" | "));
        return new ApprovalHistoryDto(t.getName(), t.getAssignee(), t.getStartTime(), t.getEndTime(),
                StringUtils.hasText(comment) ? comment : null);
    }

    private TaskDto toTaskDto(Task task) {
        Map<String, Object> vars = task.getProcessVariables();
        return new TaskDto(
                task.getId(),
                task.getName(),
                task.getAssignee(),
                task.getProcessInstanceId(),
                asLong(vars.get(BusinessTripVariables.BUSINESS_TRIP_ID)),
                stringOf(vars.get(BusinessTripVariables.REQUESTER_ID)),
                asLong(vars.get(BusinessTripVariables.ESTIMATED_COST)),
                task.getCreateTime()
        );
    }

    private static Long asLong(Object value) {
        return value instanceof Number n ? n.longValue() : null;
    }

    private static String stringOf(Object value) {
        return value != null ? value.toString() : null;
    }
}
