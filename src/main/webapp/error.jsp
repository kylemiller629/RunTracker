<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="pageTitle" value="Error" scope="request" />
<c:set var="statusCode" value="${requestScope['javax.servlet.error.status_code']}" />

<!DOCTYPE html>
<html>

<c:import url="/head.jsp" />

<body data-bs-theme="dark">

<c:import url="/header.jsp" />

<main class="container my-5">

    <div class="card shadow-sm border-0">
        <div class="card-body p-5 text-center">

            <h1 class="display-1 fw-bold text-primary">
                <c:out value="${statusCode}" default="Error" />
            </h1>

            <c:choose>
                <c:when test="${statusCode == 400}">
                    <h2>Bad Request</h2>
                    <p class="text-muted">The information provided was invalid. Please check your input and try again.</p>
                </c:when>

                <c:when test="${statusCode == 403}">
                    <h2>Access Denied</h2>
                    <p class="text-muted">You do not have permission to access this page.</p>
                </c:when>

                <c:when test="${statusCode == 404}">
                    <h2>Page Not Found</h2>
                    <p class="text-muted">The page or resource you are looking for could not be found.</p>
                </c:when>

                <c:when test="${statusCode == 405}">
                    <h2>Method Not Allowed</h2>
                    <p class="text-muted">This action is not supported.</p>
                </c:when>

                <c:when test="${statusCode == 500}">
                    <h2>Something Went Wrong</h2>
                    <p class="text-muted">MileMarker encountered an unexpected error. Please try again later.</p>
                </c:when>

                <c:otherwise>
                    <h2>Something Went Wrong</h2>
                    <p class="text-muted">An unexpected error occurred. Please try again.</p>
                </c:otherwise>
            </c:choose>

            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary mt-3">Return to Dashboard</a>
                </c:when>

                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/home" class="btn btn-primary mt-3">Return to Home</a>
                </c:otherwise>
            </c:choose>

        </div>
    </div>

</main>

<c:import url="/scripts.jsp" />

</body>
</html>