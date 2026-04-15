package com.zekumoru.library.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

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

        request.getRequestDispatcher("/WEB-INF/views/books.jsp").forward(request, response);
	}

	private void showBookDetails(HttpServletRequest request, HttpServletResponse response, Book book) throws ServletException, IOException {
		request.setAttribute("book", book);
		request.getRequestDispatcher("/WEB-INF/views/book-details.jsp").forward(request, response);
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

}
