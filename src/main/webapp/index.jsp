<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%-- Page d'accueil : on envoie simplement vers le tableau de bord (le filtre redirige vers le login si besoin) --%>
<% response.sendRedirect(request.getContextPath() + "/dashboard"); %>
