package dev.kof.runtime;

/**
 * Event handed from a {@link KofJsWsConnection} frame loop to the KofJS pump
 * thread: a TEXT message ({@code getText()} non-null) or the connection close
 * notification ({@code getText()} null).
 */
public final class KofJsWsEvent {

    private final KofJsWsConnection connection;
    private final String text;

    KofJsWsEvent(KofJsWsConnection connection, String text) {
        this.connection = connection;
        this.text = text;
    }

    public KofJsWsConnection getConnection() {
        return connection;
    }

    public String getText() {
        return text;
    }
}
