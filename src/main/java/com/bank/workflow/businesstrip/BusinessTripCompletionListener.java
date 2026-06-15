package com.bank.workflow.businesstrip;

import com.bank.workflow.businesstrip.domain.BusinessTripRequest;
import com.bank.workflow.businesstrip.domain.BusinessTripStatus;
import com.bank.workflow.businesstrip.repository.BusinessTripRepository;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.ExecutionListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Execution listener gắn ở các end event của quy trình đi công tác.
 * Khi quy trình kết thúc, cập nhật trạng thái cuối (APPROVED/REJECTED) về bảng domain.
 * Tham chiếu trong BPMN qua {@code delegateExpression="${businessTripCompletionListener}"}.
 */
@Component("businessTripCompletionListener")
public class BusinessTripCompletionListener implements ExecutionListener {

    private static final Logger log = LoggerFactory.getLogger(BusinessTripCompletionListener.class);

    private final transient BusinessTripRepository repository;

    public BusinessTripCompletionListener(BusinessTripRepository repository) {
        this.repository = repository;
    }

    @Override
    public void notify(DelegateExecution execution) {
        Object rawId = execution.getVariable(BusinessTripVariables.BUSINESS_TRIP_ID);
        if (rawId == null) {
            log.warn("Process instance {} không có biến {}", execution.getProcessInstanceId(),
                    BusinessTripVariables.BUSINESS_TRIP_ID);
            return;
        }
        Long tripId = ((Number) rawId).longValue();
        BusinessTripRequest trip = repository.findById(tripId).orElse(null);
        if (trip == null) {
            log.warn("Không tìm thấy đơn đi công tác id={} khi kết thúc quy trình", tripId);
            return;
        }

        String activityId = execution.getCurrentActivityId();
        if (BusinessTripVariables.END_APPROVED.equals(activityId)) {
            trip.setStatus(BusinessTripStatus.APPROVED);
        } else {
            trip.setStatus(BusinessTripStatus.REJECTED);
            Object reason = execution.getVariable(BusinessTripVariables.REJECT_REASON);
            trip.setRejectReason(reason != null ? reason.toString() : "Không nêu lý do");
        }
        repository.save(trip);
        log.info("Đơn đi công tác id={} kết thúc với trạng thái {}", tripId, trip.getStatus());
    }
}
