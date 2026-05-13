package com.example.handyhire;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class NotificationHelper {

    public static void sendNotification(String recipientId, String senderId, String senderName,
                                        String type, String title, String body,
                                        String chatRoomId, String offerId) {

        if (recipientId == null || recipientId.equals(senderId)) return;

        String notifId = FirebaseFirestore.getInstance()
                .collection("notifications").document().getId();

        NotificationModel n = new NotificationModel(
                notifId, recipientId, senderId, senderName,
                type, title, body, System.currentTimeMillis()
        );
        n.setChatRoomId(chatRoomId);
        n.setOfferId(offerId);

        FirebaseFirestore.getInstance()
                .collection("notifications").document(notifId).set(n);
    }

    public static void markAsRead(String notificationId) {
        Map<String, Object> update = new HashMap<>();
        update.put("read", true);
        FirebaseFirestore.getInstance()
                .collection("notifications").document(notificationId).update(update);
    }

    public static void markAllAsRead(String userId) {
        FirebaseFirestore.getInstance()
                .collection("notifications")
                .whereEqualTo("userId", userId)
                .whereEqualTo("read", false)
                .get()
                .addOnSuccessListener(snapshots -> {
                    for (com.google.firebase.firestore.DocumentSnapshot doc : snapshots.getDocuments()) {
                        doc.getReference().update("read", true);
                    }
                });
    }
}