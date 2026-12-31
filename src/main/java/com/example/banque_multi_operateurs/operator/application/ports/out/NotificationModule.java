package com.example.banque_multi_operateurs.operator.application.ports.out;

import com.example.banque_multi_operateurs.user.domaine.model.User;

public interface NotificationModule {

    void notifyClient(User client, String message);
}
