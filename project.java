public class project {
	private static final int DEFAULT_PORT = 8080;

	public static void main(String[] args) throws java.io.IOException {
		int port = args.length == 0 ? DEFAULT_PORT : Integer.parseInt(args[0]);
		if (port < 1 || port > 65535) {
			throw new IllegalArgumentException("Port must be between 1 and 65535.");
		}

		java.nio.file.Path page = java.nio.file.Path.of("index.html").toAbsolutePath().normalize();
		if (!java.nio.file.Files.isRegularFile(page)) {
			throw new java.io.FileNotFoundException("index.html was not found in " + page.getParent());
		}

		com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer.create(
				new java.net.InetSocketAddress("127.0.0.1", port), 0);
		server.createContext("/", exchange -> {
			if (!"GET".equals(exchange.getRequestMethod())) {
				exchange.getResponseHeaders().set("Allow", "GET");
				exchange.sendResponseHeaders(405, -1);
				exchange.close();
				return;
			}
			if (!"/".equals(exchange.getRequestURI().getPath())) {
				exchange.sendResponseHeaders(404, -1);
				exchange.close();
				return;
			}

			byte[] content = java.nio.file.Files.readAllBytes(page);
			exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
			exchange.getResponseHeaders().set("Cache-Control", "no-store");
			exchange.sendResponseHeaders(200, content.length);
			try (java.io.OutputStream response = exchange.getResponseBody()) {
				response.write(content);
			}
		});
		server.start();
		Runtime.getRuntime().addShutdownHook(new Thread(() -> server.stop(0)));
		System.out.println("專注工作室已啟動：http://127.0.0.1:" + port + "/");
	}
}
