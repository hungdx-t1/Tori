package com.dianxin.tori.server.commands.console;

import com.dianxin.tori.base.annotations.ReleasedSince;
import com.dianxin.tori.base.console.commands.AbstractConsoleCommand;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;
import java.net.*;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;

/**
 * @author chatgpt.com
 */
@ReleasedSince("27.0")
public class TelnetConsoleCommand extends AbstractConsoleCommand {

    private static final int DEFAULT_TIMEOUT = 5000;
    private static final int DEFAULT_REPEAT = 1;
    private static final int DEFAULT_DELAY = 1000;

    private static final int MAX_TIMEOUT = 120000;
    private static final int MAX_REPEAT = 100;
    private static final int MAX_DELAY = 60000;

    public TelnetConsoleCommand() {
        super("telnet");
    }

    @Override
    public void execute(String[] args) {
        try {
            Options options = parseArguments(args);

            if (options.help) {
                showUsage();
                return;
            }

            if (options.host == null || options.host.isBlank()) {
                showUsage();
                return;
            }

            if (options.port < 1 || options.port > 65535) {
                getLogger().error("Invalid or missing port.");
                showUsage();
                return;
            }

            if (!isSupportedProtocol(options.protocol)) {
                getLogger().error(
                        "Unsupported protocol: {}",
                        options.protocol
                );
                showUsage();
                return;
            }

            runDiagnostics(options);

        } catch (IllegalArgumentException e) {
            getLogger().error("{}", e.getMessage());
        }
    }

    // --------------------------------------------------
    // Argument parser
    // --------------------------------------------------

    private Options parseArguments(String[] args) {
        Options options = new Options();

        List<String> positional = new ArrayList<>();

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];

            switch (arg.toLowerCase(Locale.ROOT)) {
                case "--help":
                case "-h":
                    options.help = true;
                    break;

                case "--verbose":
                case "-v":
                    options.verbose = true;
                    break;

                case "--timeout":
                    options.timeout = parseOptionValue(
                            args, ++i, "--timeout"
                    );
                    break;

                case "--repeat":
                    options.repeat = parseOptionValue(
                            args, ++i, "--repeat"
                    );
                    break;

                case "--delay":
                case "--interval":
                    options.delay = parseOptionValue(
                            args, ++i, arg
                    );
                    break;

                default:
                    if (arg.startsWith("--")) {
                        throw new IllegalArgumentException(
                                "Unknown option: " + arg
                        );
                    }

                    positional.add(arg);
                    break;
            }
        }

        if (options.help) {
            return options;
        }

        if (positional.isEmpty()) {
            throw new IllegalArgumentException(
                    "Missing host argument."
            );
        }

        options.host = positional.get(0);

        if (positional.size() >= 2) {
            try {
                options.port = Integer.parseInt(positional.get(1));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Port must be a valid number."
                );
            }
        }

        if (positional.size() >= 3) {
            options.protocol = positional.get(2)
                    .toLowerCase(Locale.ROOT);
        }

        if (positional.size() > 3) {
            throw new IllegalArgumentException(
                    "Too many positional arguments."
            );
        }

        if (options.port == -1) {
            options.port = getDefaultPort(options.protocol);
        }

        validateOptions(options);

        return options;
    }

    private int parseOptionValue(
            String[] args,
            int index,
            String option
    ) {
        if (index >= args.length) {
            throw new IllegalArgumentException(
                    "Missing value for " + option
            );
        }

        try {
            return Integer.parseInt(args[index]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Invalid value for " + option
            );
        }
    }

    private void validateOptions(Options options) {
        if (options.timeout < 1 || options.timeout > MAX_TIMEOUT) {
            throw new IllegalArgumentException(
                    "Timeout must be between 1 and "
                            + MAX_TIMEOUT + "ms."
            );
        }

        if (options.repeat < 1 || options.repeat > MAX_REPEAT) {
            throw new IllegalArgumentException(
                    "Repeat must be between 1 and "
                            + MAX_REPEAT + "."
            );
        }

        if (options.delay < 0 || options.delay > MAX_DELAY) {
            throw new IllegalArgumentException(
                    "Delay must be between 0 and "
                            + MAX_DELAY + "ms."
            );
        }
    }

    // --------------------------------------------------
    // Diagnostics
    // --------------------------------------------------

    private void runDiagnostics(Options options) {
        getLogger().info(
                "Connecting to {}:{} ({})",
                options.host,
                options.port,
                options.protocol.toUpperCase(Locale.ROOT)
        );

        getLogger().info(
                "Timeout: {}ms | Repeat: {} | Delay: {}ms",
                options.timeout,
                options.repeat,
                options.delay
        );

        int successful = 0;
        int failed = 0;

        long totalLatency = 0;
        long minLatency = Long.MAX_VALUE;
        long maxLatency = Long.MIN_VALUE;

        long totalStart = System.nanoTime();

        for (int i = 1; i <= options.repeat; i++) {
            long start = System.nanoTime();

            try {
                testConnection(options);

                long latency = elapsedMillis(start);

                successful++;
                totalLatency += latency;

                minLatency = Math.min(minLatency, latency);
                maxLatency = Math.max(maxLatency, latency);

                getLogger().info(
                        "[{}/{}] SUCCESS - {}ms",
                        i,
                        options.repeat,
                        latency
                );

            } catch (Exception e) {
                long latency = elapsedMillis(start);

                failed++;

                getLogger().error(
                        "[{}/{}] FAILED - {}ms",
                        i,
                        options.repeat,
                        latency
                );

                if (options.verbose) {
                    getLogger().error(
                            "Reason: {}",
                            getRootCause(e).getMessage()
                    );
                }
            }

            if (i < options.repeat && options.delay > 0) {
                try {
                    Thread.sleep(options.delay);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    getLogger().warn("Diagnostic interrupted.");
                    break;
                }
            }
        }

        long totalTime = elapsedMillis(totalStart);
        int total = successful + failed;

        printSummary(
                options,
                successful,
                failed,
                total,
                totalLatency,
                minLatency,
                maxLatency,
                totalTime
        );
    }

    private void testConnection(Options options) throws Exception {
        switch (options.protocol) {
            case "http":
            case "https":
                testHttp(options);
                break;

            case "ws":
            case "wss":
                testWebSocket(options);
                break;

            case "ftp":
                testFtp(options);
                break;

            default:
                testTcp(options);
                break;
        }
    }

    // --------------------------------------------------
    // TCP
    // --------------------------------------------------

    private void testTcp(Options options) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(
                    new InetSocketAddress(
                            options.host,
                            options.port
                    ),
                    options.timeout
            );
        }
    }

    // --------------------------------------------------
    // HTTP / HTTPS
    // --------------------------------------------------

    private void testHttp(Options options) throws IOException {
        String url = buildUrl(
                options.protocol,
                options.host,
                options.port
        );

        HttpURLConnection connection =
                (HttpURLConnection) new URL(url).openConnection();

        connection.setRequestMethod("GET");
        connection.setConnectTimeout(options.timeout);
        connection.setReadTimeout(options.timeout);
        connection.setInstanceFollowRedirects(false);

        try {
            int status = connection.getResponseCode();

            if (options.verbose) {
                getLogger().info("HTTP Status: {}", status);
            }

            if (status == -1) {
                throw new IOException(
                        "Invalid HTTP response."
                );
            }
        } finally {
            connection.disconnect();
        }
    }

    // --------------------------------------------------
    // WebSocket / Secure WebSocket
    // --------------------------------------------------

    private void testWebSocket(Options options) throws Exception {
        String uri = buildUrl(
                options.protocol,
                options.host,
                options.port
        );

        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(
                        Duration.ofMillis(options.timeout)
                )
                .build();

        WebSocket socket = client.newWebSocketBuilder()
                .connectTimeout(
                        Duration.ofMillis(options.timeout)
                )
                .buildAsync(
                        URI.create(uri),
                        new WebSocket.Listener() {
                        }
                )
                .get(options.timeout, TimeUnit.MILLISECONDS);

        try {
            socket.sendClose(
                    WebSocket.NORMAL_CLOSURE,
                    "Network diagnostic"
            ).get(options.timeout, TimeUnit.MILLISECONDS);
        } catch (Exception ignored) {
            // Handshake already succeeded.
        }
    }

    // --------------------------------------------------
    // FTP
    // --------------------------------------------------

    private void testFtp(Options options) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(
                    new InetSocketAddress(
                            options.host,
                            options.port
                    ),
                    options.timeout
            );

            socket.setSoTimeout(options.timeout);

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            socket.getInputStream()
                    )
            );

            String banner = reader.readLine();

            if (banner == null || banner.isBlank()) {
                throw new IOException(
                        "FTP server did not return a banner."
                );
            }

            if (options.verbose) {
                getLogger().info("FTP Banner: {}", banner);
            }
        }
    }

    // --------------------------------------------------
    // Summary
    // --------------------------------------------------

    private void printSummary(
            Options options,
            int successful,
            int failed,
            int total,
            long totalLatency,
            long minLatency,
            long maxLatency,
            long totalTime
    ) {
        double average = successful > 0
                ? (double) totalLatency / successful
                : 0;

        double successRate = total > 0
                ? (double) successful / total * 100
                : 0;

        getLogger().info("-----------------------------------");
        getLogger().info("Network Diagnostic Summary");
        getLogger().info("-----------------------------------");

        getLogger().info("Host: {}", options.host);
        getLogger().info("Port: {}", options.port);
        getLogger().info("Protocol: {}", options.protocol.toUpperCase(Locale.ROOT));

        getLogger().info("Total attempts: {}", total);
        getLogger().info("Successful: {}", successful);
        getLogger().info("Failed: {}", failed);

        getLogger().info(
                "Success rate: {}%",
                String.format(Locale.ROOT, "%.2f", successRate)
        );

        if (successful > 0) {
            getLogger().info(
                    "Average latency: {}ms",
                    String.format(Locale.ROOT, "%.2f", average)
            );

            getLogger().info("Min latency: {}ms", minLatency);
            getLogger().info("Max latency: {}ms", maxLatency);
        } else {
            getLogger().info("Latency statistics: N/A");
        }

        getLogger().info("Total duration: {}ms", totalTime);
        getLogger().info("-----------------------------------");
    }

    // --------------------------------------------------
    // Utilities
    // --------------------------------------------------

    private String buildUrl(
            String protocol,
            String host,
            int port
    ) {
        String formattedHost = host;

        if (host.contains(":") && !host.startsWith("[")) {
            formattedHost = "[" + host + "]";
        }

        return protocol + "://" + formattedHost + ":" + port + "/";
    }

    private int getDefaultPort(String protocol) {
        return switch (protocol) {
            case "http", "ws" -> 80;
            case "https", "wss" -> 443;
            case "ftp" -> 21;
            default -> -1;
        };
    }

    private boolean isSupportedProtocol(String protocol) {
        return protocol.equals("tcp")
                || protocol.equals("http")
                || protocol.equals("https")
                || protocol.equals("ws")
                || protocol.equals("wss")
                || protocol.equals("ftp");
    }

    private long elapsedMillis(long start) {
        return TimeUnit.NANOSECONDS.toMillis(
                System.nanoTime() - start
        );
    }

    private Throwable getRootCause(Throwable throwable) {
        while ((throwable instanceof CompletionException
                || throwable.getCause() != null)
                && throwable.getCause() != null) {
            throwable = throwable.getCause();
        }

        return throwable;
    }

    private void showUsage() {
        getLogger().info("Telnet Network Diagnostic");
        getLogger().info("");
        getLogger().info("Usage:");
        getLogger().info(
                "telnet <host> [port] [protocol] [options]"
        );

        getLogger().info("");
        getLogger().info("Protocols:");
        getLogger().info("tcp, http, https, ws, wss, ftp");

        getLogger().info("");
        getLogger().info("Options:");
        getLogger().info("--timeout <ms>   Connection timeout (default: 5000)");
        getLogger().info("--repeat <count> Number of attempts (default: 1)");
        getLogger().info("--delay <ms>     Delay between attempts (default: 1000)");
        getLogger().info("--verbose        Show detailed errors");
        getLogger().info("--help           Show this help");

        getLogger().info("");
        getLogger().info("Examples:");
        getLogger().info("telnet google.com 443");
        getLogger().info("telnet google.com 443 https");
        getLogger().info("telnet google.com 443 tcp --repeat 5");
        getLogger().info(
                "telnet discord.com 443 wss --timeout 5000 --repeat 10 --delay 1000"
        );
    }

    // --------------------------------------------------
    // Options
    // --------------------------------------------------

    private static class Options {
        private String host;
        private int port = -1;
        private String protocol = "tcp";

        private int timeout = DEFAULT_TIMEOUT;
        private int repeat = DEFAULT_REPEAT;
        private int delay = DEFAULT_DELAY;

        private boolean verbose;
        private boolean help;
    }
}
