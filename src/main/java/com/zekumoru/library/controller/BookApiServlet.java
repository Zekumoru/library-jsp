package com.zekumoru.library.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zekumoru.library.model.dto.CreateBookDto;
import com.zekumoru.library.model.dto.UpdateBookDto;
import com.zekumoru.library.model.po.Book;
import com.zekumoru.library.model.service.BookService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/books/*")
public class BookApiServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final int DEFAULT_PAGE = 1;
	private static final int DEFAULT_SIZE = 10;

	private final BookService bookService = new BookService();
	private final ObjectMapper objectMapper = new ObjectMapper();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		try {
			handleGet(request, response);
		} catch (Exception | LinkageError e) {
			sendUnexpectedError(response, e);
		}
	}

	private void handleGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
		String pathInfo = request.getPathInfo();

		if (pathInfo == null || "/".equals(pathInfo)) {
			int size = parsePositiveInt(request.getParameter("size"), DEFAULT_SIZE);
			int page = parsePositiveInt(request.getParameter("page"), DEFAULT_PAGE);
			int total = bookService.countAll();
			int totalPages = Math.max(1, (int) Math.ceil((double) total / size));
			if (page > totalPages) page = totalPages;

			List<Book> books = bookService.getByPage(page, size);
			if (books == null) books = Collections.emptyList();

			Map<String, Object> payload = new HashMap<>();
			payload.put("data", books);
			payload.put("page", page);
			payload.put("size", size);
			payload.put("total", total);
			payload.put("totalPages", totalPages);
			sendJson(response, HttpServletResponse.SC_OK, payload);
			return;
		}

		Integer id = parsePathId(pathInfo);
		if (id == null) {
			sendMessage(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid book id");
			return;
		}

		Book book = bookService.getById(id);
		if (book == null) {
			sendMessage(response, HttpServletResponse.SC_NOT_FOUND, "Book not found");
			return;
		}

		Map<String, Object> payload = new HashMap<>();
		payload.put("data", book);
		sendJson(response, HttpServletResponse.SC_OK, payload);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		try {
			String pathInfo = request.getPathInfo();
			if (pathInfo != null && !"/".equals(pathInfo)) {
				sendMessage(response, HttpServletResponse.SC_BAD_REQUEST, "Use /api/books to create a book");
				return;
			}

			CreateBookDto dto;
			try {
				dto = objectMapper.readValue(request.getInputStream(), CreateBookDto.class);
			} catch (IOException e) {
				sendMessage(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid JSON body");
				return;
			}

			String title = clean(dto.getTitle());
			String author = clean(dto.getAuthor());

			if (isBlank(title) || isBlank(author)) {
				sendMessage(response, HttpServletResponse.SC_BAD_REQUEST, "Title and author are required");
				return;
			}

			dto.setTitle(title);
			dto.setAuthor(author);
			Book created = bookService.create(dto);

			if (created == null) {
				sendMessage(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to create book");
				return;
			}

			Map<String, Object> payload = new HashMap<>();
			payload.put("message", "Book created successfully");
			payload.put("data", created);
			sendJson(response, HttpServletResponse.SC_CREATED, payload);
		} catch (Exception | LinkageError e) {
			sendUnexpectedError(response, e);
		}
	}

	@Override
	protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		try {
			Integer id = parsePathId(request.getPathInfo());
			if (id == null) {
				sendMessage(response, HttpServletResponse.SC_BAD_REQUEST, "Book id is required");
				return;
			}

			UpdateBookDto dto;
			try {
				dto = objectMapper.readValue(request.getInputStream(), UpdateBookDto.class);
			} catch (IOException e) {
				sendMessage(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid JSON body");
				return;
			}

			String title = clean(dto.getTitle());
			String author = clean(dto.getAuthor());

			if (isBlank(title) || isBlank(author)) {
				sendMessage(response, HttpServletResponse.SC_BAD_REQUEST, "Title and author are required");
				return;
			}

			dto.setTitle(title);
			dto.setAuthor(author);
			Book updated = bookService.update(id, dto);

			if (updated == null) {
				sendMessage(response, HttpServletResponse.SC_NOT_FOUND, "Book not found");
				return;
			}

			Map<String, Object> payload = new HashMap<>();
			payload.put("message", "Book updated successfully");
			payload.put("data", updated);
			sendJson(response, HttpServletResponse.SC_OK, payload);
		} catch (Exception | LinkageError e) {
			sendUnexpectedError(response, e);
		}
	}

	@Override
	protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		try {
			Integer id = parsePathId(request.getPathInfo());
			if (id == null) {
				sendMessage(response, HttpServletResponse.SC_BAD_REQUEST, "Book id is required");
				return;
			}

			boolean deleted = bookService.delete(id);
			if (!deleted) {
				sendMessage(response, HttpServletResponse.SC_NOT_FOUND, "Book not found");
				return;
			}

			sendMessage(response, HttpServletResponse.SC_OK, "Book deleted successfully");
		} catch (Exception | LinkageError e) {
			sendUnexpectedError(response, e);
		}
	}

	private Integer parsePathId(String pathInfo) {
		if (pathInfo == null || "/".equals(pathInfo)) return null;

		try {
			return Integer.parseInt(pathInfo.substring(1));
		} catch (NumberFormatException e) {
			return null;
		}
	}

	private int parsePositiveInt(String value, int fallback) {
		if (value == null || value.isBlank()) return fallback;
		try {
			int parsed = Integer.parseInt(value);
			return parsed > 0 ? parsed : fallback;
		} catch (NumberFormatException e) {
			return fallback;
		}
	}

	private void sendMessage(HttpServletResponse response, int statusCode, String message) throws IOException {
		Map<String, Object> payload = new HashMap<>();
		payload.put("message", message);
		sendJson(response, statusCode, payload);
	}

	private void sendUnexpectedError(HttpServletResponse response, Throwable error) throws IOException {
		String message = "Something went wrong while processing the request";
		if (error instanceof LinkageError) {
			message = "The database connection could not be initialized. Check that the MySQL driver is deployed with the web app.";
		}

		sendMessage(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, message);
	}

	private void sendJson(HttpServletResponse response, int statusCode, Map<String, Object> payload) throws IOException {
		response.setStatus(statusCode);
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		objectMapper.writeValue(response.getWriter(), payload);
	}

	private String clean(String value) {
		if (value == null) return "";
		return value.trim();
	}

	private boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
}
