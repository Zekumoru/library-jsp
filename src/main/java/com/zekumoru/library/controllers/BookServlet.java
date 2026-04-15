package com.zekumoru.library.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zekumoru.library.model.dto.CreateBookDto;
import com.zekumoru.library.model.dto.UpdateBookDto;
import com.zekumoru.library.model.po.Book;
import com.zekumoru.library.model.service.BookService;

@WebServlet("/books/*")
public class BookServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private final BookService bookService = new BookService();
	private final ObjectMapper objectMapper = new ObjectMapper();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		response.setContentType("text/html");
		response.setCharacterEncoding("UTF-8");
		
	    String pathInfo = request.getPathInfo();
		
	    // GET /books or /books?page=1&size=10
	    if (pathInfo == null || "/".equals(pathInfo)) {
	        int page = 1;
	        int size = 10;

	        String pageParam = request.getParameter("page");
	        String sizeParam = request.getParameter("size");

	        if (pageParam != null) page = Integer.parseInt(pageParam);
	        if (sizeParam != null) size = Integer.parseInt(sizeParam);

	        var books = bookService.getByPage(page, size);
	        int total = bookService.countAll();

	        response.getWriter().write(BookView.books(books, page, size, total, request.getContextPath()));
	        return;
	    }
	    
	    // GET /books/5
	    String idPart = pathInfo.substring(1); // removes leading "/"
	    try {
	        int id = Integer.parseInt(idPart);

	        Book book = bookService.getById(id);
	        if (book == null) {
	        	sendStatusPayload(response, HttpServletResponse.SC_NOT_FOUND, "Book not found");
	            return;
	        }

	        objectMapper.writeValue(response.getWriter(), book);
	    } catch (NumberFormatException e) {
        	sendStatusPayload(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid book id");
	    }
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	    response.setContentType("application/json");
	    response.setCharacterEncoding("UTF-8");
	    
	    try {
	    	CreateBookDto dto = objectMapper.readValue(request.getInputStream(), CreateBookDto.class);
	    	
	    	boolean isTitleValid = dto.getTitle() != null && !dto.getTitle().isBlank();
	    	boolean isAuthorValid = dto.getAuthor() != null && !dto.getAuthor().isBlank();
	    	if (!isTitleValid || !isAuthorValid) {
	    		sendStatusPayload(response, HttpServletResponse.SC_BAD_REQUEST, "Title and author are required");
	    		return;
	    	}
	    	
	    	Book created = bookService.create(dto);
	    	
	    	if (created == null) {
	    		sendStatusPayload(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to create book");
	    		return;
	    	}
	    	
	    	sendStatusPayload(response, HttpServletResponse.SC_CREATED, "Book created successfully", payload -> {
	    		payload.put("data", created);
	    	});
	    } catch (Exception e) {
	    	sendStatusPayload(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid JSON body");
	    }
	}
	
	@Override
	protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	    response.setContentType("application/json");
	    response.setCharacterEncoding("UTF-8");
	    
	    String pathInfo = request.getPathInfo();
	    
	    if (pathInfo == null || "/".equals(pathInfo)) {
	        sendStatusPayload(response, HttpServletResponse.SC_BAD_REQUEST, "Book id is required");
	        return;
	    }

	    String idPart = pathInfo.substring(1);

	    try {
	        int id = Integer.parseInt(idPart);

	        UpdateBookDto dto = objectMapper.readValue(request.getInputStream(), UpdateBookDto.class);

	        boolean isTitleValid = dto.getTitle() != null && !dto.getTitle().isBlank();
	        boolean isAuthorValid = dto.getAuthor() != null && !dto.getAuthor().isBlank();
	        if (!isTitleValid || !isAuthorValid) {
	            sendStatusPayload(response, HttpServletResponse.SC_BAD_REQUEST, "Title and author are required");
	            return;
	        }

	        Book updated = bookService.update(id, dto);

	        if (updated == null) {
	            sendStatusPayload(response, HttpServletResponse.SC_NOT_FOUND, "Book not found");
	            return;
	        }

	        sendStatusPayload(response, HttpServletResponse.SC_OK, "Book updated successfully", payload -> {
	            payload.put("data", updated);
	        });

	    } catch (NumberFormatException e) {
	        sendStatusPayload(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid book id");
	    } catch (Exception e) {
	        sendStatusPayload(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid JSON body");
	    }
	}
	
	@Override
	protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	    response.setContentType("application/json");
	    response.setCharacterEncoding("UTF-8");

	    String pathInfo = request.getPathInfo();

	    if (pathInfo == null || "/".equals(pathInfo)) {
	        sendStatusPayload(response, HttpServletResponse.SC_BAD_REQUEST, "Book id is required");
	        return;
	    }

	    String idPart = pathInfo.substring(1);

	    try {
	        int id = Integer.parseInt(idPart);

	        boolean deleted = bookService.delete(id);

	        if (!deleted) {
	            sendStatusPayload(response, HttpServletResponse.SC_NOT_FOUND, "Book not found");
	            return;
	        }

	        sendStatusPayload(response, HttpServletResponse.SC_OK, "Book deleted successfully");
	    } catch (NumberFormatException e) {
	        sendStatusPayload(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid book id");
	    }
	}
	
	private void sendStatusPayload(HttpServletResponse response, int statusCode, String message) throws IOException {
		sendStatusPayload(response, statusCode, message, null);
	}
	
	private void sendStatusPayload(HttpServletResponse response, int statusCode, String message, Consumer<Map<String, Object>> modifier) throws IOException {
	    response.setStatus(statusCode);

	    Map<String, Object> payload = new HashMap<>();
	    payload.put("status_code", statusCode);
	    payload.put("message", message);

	    if (modifier != null) modifier.accept(payload);

	    objectMapper.writeValue(response.getWriter(), payload);
	}
}
