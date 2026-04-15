<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
	request.setAttribute("pageTitle", "Library JSP");
%>
<%@ include file="/WEB-INF/include/header.jsp" %>

<main class="page">
	<section class="intro">
		<p class="eyebrow">JSP + Servlet MVC</p>
		<h1>Library JSP</h1>
		<p>
			Manage the books stored in the database with ordinary servlet requests,
			request attributes, JSP views, and server-side forms.
		</p>
		<a class="button" href="<%= request.getContextPath() %>/books">Open books</a>
	</section>
</main>

<%@ include file="/WEB-INF/include/footer.jsp" %>
