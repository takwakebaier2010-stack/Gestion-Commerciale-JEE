<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>
<% List<Historique> operations = (List<Historique>) request.getAttribute("operations"); %>

<div class="card">
    <p style="margin-top:0" class="aide">Les 200 dernières opérations enregistrées dans l'application.</p>
    <div class="tableau">
    <table>
        <thead><tr><th>Date</th><th>Utilisateur</th><th>Action</th><th>Détails</th></tr></thead>
        <tbody>
        <% if (operations.isEmpty()) { %>
            <tr><td colspan="4" class="vide">Aucune opération enregistrée.</td></tr>
        <% } %>
        <% for (Historique h : operations) { %>
            <tr>
                <td><%= Util.dateHeure(h.getDateOperation()) %></td>
                <td><%= Util.h(h.getUtilisateur()) %></td>
                <td><%= Util.h(h.getAction()) %></td>
                <td><%= Util.h(h.getDetails()) %></td>
            </tr>
        <% } %>
        </tbody>
    </table>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
