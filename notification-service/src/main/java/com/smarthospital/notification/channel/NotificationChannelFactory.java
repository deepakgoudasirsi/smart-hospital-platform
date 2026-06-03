package com.smarthospital.notification.channel;

import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Factory pattern for notification delivery channels. */
@Component
public class NotificationChannelFactory {

    private final Map<String, NotificationChannel> channels;

    public NotificationChannelFactory(List<NotificationChannel> channelList) {
        this.channels = channelList.stream()
                .collect(Collectors.toMap(NotificationChannel::getType, Function.identity()));
    }

    public NotificationChannel getChannel(String type) {
        NotificationChannel channel = channels.get(type);
        if (channel == null) {
            throw new IllegalArgumentException("Unknown channel: " + type);
        }
        return channel;
    }
}
