package com.zekumoru.library.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

import com.zekumoru.library.model.dto.CreateBookDto;
import com.zekumoru.library.model.dto.UpdateBookDto;
import com.zekumoru.library.model.po.Book;
import com.zekumoru.library.model.service.BookService;

@WebServlet("/books/*")
public class BookServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final int DEFAULT_PAGE = 1;
	private static final int DEFAULT_SIZE = 10;

	private final BookService bookService = new BookService();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.setContentType("text/html");
		response.setCharacterEncoding("UTF-8");

		try {
			handleGet(request, response);
		} catch (Exception | LinkageError e) {
			showUnexpectedError(request, response, e);
		}
	}

	private void handleGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	    String pathInfo = request.getPathInfo();
		
	    // GET /books or /books?page=1&size=10
	    if (pathInfo == null || "/".equals(pathInfo)) {
	    	showBookList(request, response);
	        return;
	    }
	    
	    // GET /books/5
	    String idPart = pathInfo.substring(1); // removes leading "/"
	    try {
	        int id = Integer.parseInt(idPart);

	        Book book = bookService.getById(id);
	        if (book == null) {
	        	showError(request, response, HttpServletResponse.SC_NOT_FOUND, "Book not found");
	            return;
	        }

	        showBookDetails(request, response, book);
	    } catch (NumberFormatException e) {
        	showError(request, response, HttpServletResponse.SC_BAD_REQUEST, "Invalid book id");
	    }
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	    response.setContentType("text/html");
	    response.setCharacterEncoding("UTF-8");
	    request.setCharacterEncoding("UTF-8");

	    try {
	    	handlePost(request, response);
	    } catch (Exception | LinkageError e) {
	    	showUnexpectedError(request, response, e);
	    }
	}

	private void handlePost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	    // HTML forms submit with GET or POST, so this field chooses the write action.
	    String action = request.getParameter("action");
	    if (action == null || action.isBlank() || "create".equals(action)) {
	    	createBook(request, response);
	    	return;
	    }

	    if ("update".equals(action)) {
	    	updateBook(request, response);
	    	return;
	    }

	    if ("delete".equals(action)) {
	    	deleteBook(request, response);
	    	return;
	    }

	    showError(request, response, HttpServletResponse.SC_BAD_REQUEST, "Unsupported book action");
	}

	private void showBookList(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int size = parsePositiveInt(request.getParameter("size"), DEFAULT_SIZE);
        int page = parsePositiveInt(request.getParameter("page"), DEFAULT_PAGE);

        int total = bookService.countAll();
        int totalPages = Math.max(1, (int) Math.ceil((double) total / size));
        if (page > totalPages) page = totalPages;

        List<Book> books = bookService.getByPage(page, size);
        if (books == null) books = Collections.emptyList();

        request.setAttribute("books", books);
        request.setAttribute("page", page);
        request.setAttribute("size", size);
        request.setAttribute("total", total);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("hasPrevious", page > 1);
        request.setAttribute("hasNext", page < totalPages);
        request.setAttribute("noticeMessage", consumeNoticeMessage(request));

        request.getRequestDispatcher("/WEB-INF/views/books.jsp").forward(request, response);
	}

	private void showBookDetails(HttpServletRequest request, HttpServletResponse response, Book book) throws ServletException, IOException {
		request.setAttribute("book", book);
		request.setAttribute("noticeMessage", consumeNoticeMessage(request));
		request.getRequestDispatcher("/WEB-INF/views/book-details.jsp").forward(request, response);
	}

	private void createBook(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String title = clean(request.getParameter("title"));
		String author = clean(request.getParameter("author"));

		if (isBlank(title) || isBlank(author)) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			request.setAttribute("errorMessage", "Title and author are required");
			request.setAttribute("formTitle", title);
			request.setAttribute("formAuthor", author);
			showBookList(request, response);
			return;
		}

		CreateBookDto dto = new CreateBookDto();
		dto.setTitle(title);
		dto.setAuthor(author);

		Book created = bookService.create(dto);
		if (created == null) {
			response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
			request.setAttribute("errorMessage", "Failed to create book");
			request.setAttribute("formTitle", title);
			request.setAttribute("formAuthor", author);
			showBookList(request, response);
			return;
		}

		setNoticeMessage(request, "Book created successfully");
		response.sendRedirect(request.getContextPath() + "/books");
	}

	private void updateBook(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		Integer id = parseBookId(request, response);
		if (id == null) return;

		Book existing = bookService.getById(id);
		if (existing == null) {
			showError(request, response, HttpServletResponse.SC_NOT_FOUND, "Book not found");
			return;
		}

		String title = clean(request.getParameter("title"));
		String author = clean(request.getParameter("author"));

		if (isBlank(title) || isBlank(author)) {
			response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
			request.setAttribute("errorMessage", "Title and author are required");
			showBookDetails(request, response, new Book(id, title, author));
			return;
		}

		UpdateBookDto dto = new UpdateBookDto();
		dto.setTitle(title);
		dto.setAuthor(author);

		Book updated = bookService.update(id, dto);
		if (updated == null) {
			showError(request, response, HttpServletResponse.SC_NOT_FOUND, "Book not found");
			return;
		}

		setNoticeMessage(request, "Book updated successfully");
		response.sendRedirect(request.getContextPath() + "/books/" + id);
	}

	private void deleteBook(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		Integer id = parseBookId(request, response);
		if (id == null) return;

		boolean deleted = bookService.delete(id);
		if (!deleted) {
			showError(request, response, HttpServletResponse.SC_NOT_FOUND, "Book not found");
			return;
		}

		setNoticeMessage(request, "Book deleted successfully");
		response.sendRedirect(request.getContextPath() + "/books");
	}

	private Integer parseBookId(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String idParam = request.getParameter("id");
		if (isBlank(idParam)) {
			showError(request, response, HttpServletResponse.SC_BAD_REQUEST, "Book id is required");
			return null;
		}

		try {
			return Integer.parseInt(idParam);
		} catch (NumberFormatException e) {
			showError(request, response, HttpServletResponse.SC_BAD_REQUEST, "Invalid book id");
			return null;
		}
	}

	private void showError(HttpServletRequest request, HttpServletResponse response, int statusCode, String message) throws ServletException, IOException {
		response.setStatus(statusCode);
		request.setAttribute("statusCode", statusCode);
		request.setAttribute("errorMessage", message);
		request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
	}

	private void showUnexpectedError(HttpServletRequest request, HttpServletResponse response, Throwable error) throws ServletException, IOException {
		if (response.isCommitted()) {
			throw new ServletException(error);
		}

		response.reset();
		response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
		response.setContentType("text/html");
		response.setCharacterEncoding("UTF-8");

		request.setAttribute("statusCode", HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
		request.setAttribute("errorMessage", getUnexpectedErrorMessage(error));
		request.setAttribute("exception", error);
		request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
	}

	private String getUnexpectedErrorMessage(Throwable error) {
		if (error instanceof LinkageError) {
			return "The database connection could not be initialized. Check that the MySQL driver is deployed with the web app.";
		}

		return "Something went wrong while processing the request";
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

	private void setNoticeMessage(HttpServletRequest request, String message) {
		request.getSession().setAttribute("noticeMessage", message);
	}

	private String consumeNoticeMessage(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session == null) return null;

		String message = (String) session.getAttribute("noticeMessage");
		session.removeAttribute("noticeMessage");
		return message;
	}

	private String clean(String value) {
		if (value == null) return "";
		return value.trim();
	}

	private boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
}
