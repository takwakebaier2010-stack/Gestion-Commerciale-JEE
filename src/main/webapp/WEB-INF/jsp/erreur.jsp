<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%
    // Cette page sert pour les erreurs techniques (base indisponible) et les erreurs 404 / 500
    if (request.getAttribute("titre") == null) {
        request.setAttribute("titre", "Page introuvable ou erreur");
    }
    String detail = (String) request.getAttribute("messageErreur");
%>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>

<div class="card centre">
    <h2>Un problème est survenu</h2>
    <% if (detail != null) { %>
        <p>L'opération n'a pas pu être effectuée. Vérifiez que SQL Server est démarré et que le fichier
           <code>db.properties</code> est correct.</p>
        <p class="aide">Détail technique : <%= Util.h(detail) %></p>
    <% } else { %>
        <p>La page demandée n'existe pas ou une erreur est survenue.</p>
    <% } %>
    <a class="btn" href="<%= ctx %>/dashboard">Retour au tableau de bord</a>
</div>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
