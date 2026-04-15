<%
	String pageTitle = (String) request.getAttribute("pageTitle");
	if (pageTitle == null || pageTitle.isBlank()) {
		pageTitle = "Library JSP";
	}

	String headerContextPath = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="en">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title><%= pageTitle %></title>
	<link rel="stylesheet" href="<%= headerContextPath %>/styles.css">
	<script src="<%= headerContextPath %>/script.js" defer></script>
</head>
<body>
	<header class="site-header">
		<div class="site-header__content">
			<a class="brand" href="<%= headerContextPath %>/index.jsp">Library JSP</a>
			<nav class="site-nav" aria-label="Main navigation">
				<a href="<%= headerContextPath %>/index.jsp">Home</a>
				<a href="<%= headerContextPath %>/books">Books</a>
			</nav>
		</div>
	</header>
