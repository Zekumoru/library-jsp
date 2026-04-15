<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.Collections" %>
<%@ page import="java.util.List" %>
<%@ page import="com.zekumoru.library.model.po.Book" %>
<%!
	private String escapeHtml(String value) {
		if (value == null) return "";
		return value
			.replace("&", "&amp;")
			.replace("<", "&lt;")
			.replace(">", "&gt;")
			.replace("\"", "&quot;")
			.replace("'", "&#39;");
	}
%>
<%
	request.setAttribute("pageTitle", "Books");


	@SuppressWarnings("unchecked")
	List<Book> books = (List<Book>) request.getAttribute("books");
	if (books == null) {
		books = Collections.emptyList();
	}

	int pageNumber = (Integer) request.getAttribute("page");
	int pageSize = (Integer) request.getAttribute("size");
	int totalBooks = (Integer) request.getAttribute("total");
	int totalPages = (Integer) request.getAttribute("totalPages");
	boolean hasPrevious = (Boolean) request.getAttribute("hasPrevious");
	boolean hasNext = (Boolean) request.getAttribute("hasNext");

	String noticeMessage = (String) request.getAttribute("noticeMessage");
	String errorMessage = (String) request.getAttribute("errorMessage");
	String formTitle = (String) request.getAttribute("formTitle");
	String formAuthor = (String) request.getAttribute("formAuthor");
	String contextPath = request.getContextPath();
%>
<%@ include file="/WEB-INF/include/header.jsp" %>

<main class="page">
	<section class="page-title">
		<p class="eyebrow">Catalog</p>
		<h1>Books</h1>
		<p>Page <%= pageNumber %> of <%= totalPages %>. Total books: <%= totalBooks %>.</p>
	</section>

	<% if (noticeMessage != null) { %>
		<p class="message message--success"><%= escapeHtml(noticeMessage) %></p>
	<% } %>

	<% if (errorMessage != null) { %>
		<p class="message message--error"><%= escapeHtml(errorMessage) %></p>
	<% } %>

	<section class="panel">
		<h2>Create Book</h2>
		<form class="book-form" action="<%= contextPath %>/books" method="post">
			<input type="hidden" name="action" value="create">

			<label>
				<span>Title</span>
				<input type="text" name="title" value="<%= escapeHtml(formTitle) %>" required>
			</label>

			<label>
				<span>Author</span>
				<input type="text" name="author" value="<%= escapeHtml(formAuthor) %>" required>
			</label>

			<button class="button" type="submit">Create</button>
		</form>
	</section>

	<section class="panel">
		<h2>Book List</h2>

		<div class="table-wrap">
			<table>
				<thead>
					<tr>
						<th>ID</th>
						<th>Title</th>
						<th>Author</th>
						<th>Detail</th>
					</tr>
				</thead>
				<tbody>
					<% if (books.isEmpty()) { %>
						<tr>
							<td colspan="4" class="empty-state">No books found.</td>
						</tr>
					<% } else { %>
						<% for (Book book : books) { %>
							<tr>
								<td><%= book.getId() %></td>
								<td><%= escapeHtml(book.getTitle()) %></td>
								<td><%= escapeHtml(book.getAuthor()) %></td>
								<td>
									<a class="button button--secondary" href="<%= contextPath %>/books/<%= book.getId() %>">Open</a>
								</td>
							</tr>
						<% } %>
					<% } %>
				</tbody>
			</table>
		</div>

		<nav class="pagination" aria-label="Book pages">
			<% if (hasPrevious) { %>
				<a class="button button--secondary" href="<%= contextPath %>/books?page=<%= pageNumber - 1 %>&amp;size=<%= pageSize %>">Back</a>
			<% } else { %>
				<span class="button button--secondary button--disabled" aria-disabled="true">Back</span>
			<% } %>

			<span>Page <%= pageNumber %> / <%= totalPages %></span>

			<% if (hasNext) { %>
				<a class="button button--secondary" href="<%= contextPath %>/books?page=<%= pageNumber + 1 %>&amp;size=<%= pageSize %>">Next</a>
			<% } else { %>
				<span class="button button--secondary button--disabled" aria-disabled="true">Next</span>
			<% } %>
		</nav>
	</section>
</main>

<%@ include file="/WEB-INF/include/footer.jsp" %>
