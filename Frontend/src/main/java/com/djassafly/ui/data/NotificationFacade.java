package com.djassafly.ui.data;

import com.djassafly.ui.data.dto.NotificationRow;

import java.util.List;

public interface NotificationFacade {
    List<NotificationRow> notifications();

    void toutMarquerCommeLu();
}
