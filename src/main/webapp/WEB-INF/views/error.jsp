<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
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
	request.setAttribute("pageTitle", "Error");

	Integer statusCode = (Integer) request.getAttribute("statusCode");
	String errorMessage = (String) request.getAttribute("errorMessage");
	String requestUri = (String) request.getAttribute("jakarta.servlet.error.request_uri");
	Throwable exception = (Throwable) request.getAttribute("jakarta.servlet.error.exception");

	if (statusCode == null) {
		statusCode = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
	}
	if (errorMessage == null) {
		errorMessage = (String) request.getAttribute("jakarta.servlet.error.message");
	}
	if ((errorMessage == null || errorMessage.isBlank()) && exception != null) {
		errorMessage = exception.getMessage();
	}

	if (statusCode == null) {
		statusCode = 500;
	}
	
	if (errorMessage == null) {
		errorMessage = "Something went wrong while processing the request";
	}
%>
<%@ include file="/WEB-INF/include/header.jsp" %>

<main class="page">
	<section class="panel">
		<p class="eyebrow">HTTP <%= statusCode %></p>
		<h1>Error</h1>
		<p><%= escapeHtml(errorMessage) %></p>
		<% if (requestUri != null) { %>
			<p>Request: <%= escapeHtml(requestUri) %></p>
		<% } %>
		<a class="button" href="<%= request.getContextPath() %>/books">Back to books</a>
	</section>
</main>

<%@ include file="/WEB-INF/include/footer.jsp" %>
