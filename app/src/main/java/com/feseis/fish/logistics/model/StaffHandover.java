package com.feseis.fish.logistics.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 司机视角的交接单，列表与详情共用。
 */
public final class StaffHandover {

    private final String handoverId;
    private final String handoverNo;
    private final String lineCode;
    private final String fromSiteName;
    private final String toSiteName;
    private final int status;
    private final String statusName;
    private final int direction;
    private final String vehiclePlate;
    private final String driverName;
    private final int totalItems;
    private final int loadedItems;
    private final String departedAt;
    private final String arrivedAt;
    private final List<HandoverItem> items;

    public StaffHandover(String handoverId, String handoverNo, String lineCode,
                         String fromSiteName, String toSiteName, int status, String statusName,
                         int direction,
                         String vehiclePlate, String driverName, int totalItems, int loadedItems,
                         String departedAt, String arrivedAt, List<HandoverItem> items) {
        this.handoverId = handoverId;
        this.handoverNo = handoverNo;
        this.lineCode = lineCode;
        this.fromSiteName = fromSiteName;
        this.toSiteName = toSiteName;
        this.status = status;
        this.statusName = statusName;
        this.direction = direction;
        this.vehiclePlate = vehiclePlate;
        this.driverName = driverName;
        this.totalItems = totalItems;
        this.loadedItems = loadedItems;
        this.departedAt = departedAt;
        this.arrivedAt = arrivedAt;
        this.items = items == null ? new ArrayList<>() : new ArrayList<>(items);
    }

    public String getHandoverId() {
        return this.handoverId;
    }

    public String getHandoverNo() {
        return this.handoverNo;
    }

    public String getLineCode() {
        return this.lineCode;
    }

    public String getFromSiteName() {
        return this.fromSiteName;
    }

    public String getToSiteName() {
        return this.toSiteName;
    }

    public int getStatus() {
        return this.status;
    }

    public String getStatusName() {
        return this.statusName;
    }

    /** 1正向 2退回。 */
    public int getDirection() {
        return this.direction;
    }

    public String getVehiclePlate() {
        return this.vehiclePlate;
    }

    public String getDriverName() {
        return this.driverName;
    }

    public int getTotalItems() {
        return this.totalItems;
    }

    public int getLoadedItems() {
        return this.loadedItems;
    }

    public String getDepartedAt() {
        return this.departedAt;
    }

    public String getArrivedAt() {
        return this.arrivedAt;
    }

    public List<HandoverItem> getItems() {
        return Collections.unmodifiableList(this.items);
    }
}
