package com.bank.workflow.businesstrip;

/** Tên biến quy trình & định danh dùng chung cho nghiệp vụ đi công tác. */
public final class BusinessTripVariables {

    private BusinessTripVariables() {
    }

    /** Process definition key (khớp id trong business-trip.bpmn20.xml). */
    public static final String PROCESS_KEY = "businessTripApproval";

    // Tên biến quy trình
    public static final String BUSINESS_TRIP_ID = "businessTripId";
    public static final String REQUESTER_ID = "requesterId";
    public static final String ESTIMATED_COST = "estimatedCost";
    public static final String APPROVED = "approved";
    public static final String REJECT_REASON = "rejectReason";

    // Id end event trong BPMN
    public static final String END_APPROVED = "endApproved";
    public static final String END_REJECTED = "endRejected";
}
