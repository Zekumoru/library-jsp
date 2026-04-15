<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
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
	request.setAttribute("pageTitle", "Book Details");

	Book book = (Book) request.getAttribute("book");
	String noticeMessage = (String) request.getAttribute("noticeMessage");
	String errorMessage = (String) request.getAttribute("errorMessage");
	String contextPath = request.getContextPath();
%>
<%@ include file="/WEB-INF/include/header.jsp" %>

<main class="page">
	<section class="page-title">
		<p class="eyebrow">Book #<%= book.getId() %></p>
		<h1><%= escapeHtml(book.getTitle()) %></h1>
		<p>Author: <%= escapeHtml(book.getAuthor()) %></p>
	</section>

	<% if (noticeMessage != null) { %>
		<p class="message message--success"><%= escapeHtml(noticeMessage) %></p>
	<% } %>

	<% if (errorMessage != null) { %>
		<p class="message message--error"><%= escapeHtml(errorMessage) %></p>
	<% } %>

	<section class="panel">
		<h2>Edit Book</h2>
		<form class="book-form" action="<%= contextPath %>/books" method="post">
			<input type="hidden" name="action" value="update">
			<input type="hidden" name="id" value="<%= book.getId() %>">

			<label>
				<span>Title</span>
				<input type="text" name="title" value="<%= escapeHtml(book.getTitle()) %>" required>
			</label>

			<label>
				<span>Author</span>
				<input type="text" name="author" value="<%= escapeHtml(book.getAuthor()) %>" required>
			</label>

			<div class="form-actions">
				<button class="button" type="submit">Save</button>
				<a class="button button--secondary" href="<%= contextPath %>/books">Back to books</a>
			</div>
		</form>
	</section>

	<section class="panel panel--danger">
		<h2>Delete Book</h2>
		<p>Delete this book from the catalog.</p>
		<form action="<%= contextPath %>/books" method="post">
			<input type="hidden" name="action" value="delete">
			<input type="hidden" name="id" value="<%= book.getId() %>">
			<button class="button button--danger" type="submit">Delete</button>
		</form>
	</section>
</main>

<%@ include file="/WEB-INF/include/footer.jsp" %>
