<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!DOCTYPE html>
<html>
<head><title>Nouvel utilisateur</title></head>
<body>
<h1>Nouvel utilisateur</h1>
<%--@elvariable id="user" type="org.spring.demo.dto.UserCreateRequest"--%>
<form:form modelAttribute="user" action="../users" method="post">
    <p>Nom : <form:input path="name"/> <form:errors path="name" cssStyle="color:red"/></p>
    <p>Email : <form:input path="email"/> <form:errors path="email" cssStyle="color:red"/></p>
    <button type="submit">Créer</button>
</form:form>
</body>
</html>