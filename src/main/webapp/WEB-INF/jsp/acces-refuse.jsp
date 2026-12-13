<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>

<div class="card centre">
    <h2>Accès refusé</h2>
    <p>Votre profil ne vous permet pas d'utiliser cette fonction.<br>
       Si vous pensez que c'est une erreur, demandez à l'administrateur de modifier vos rôles.</p>
    <a class="btn" href="<%= ctx %>/dashboard">Retour au tableau de bord</a>
</div>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
