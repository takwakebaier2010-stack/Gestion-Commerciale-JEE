<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>
<% List<Utilisateur> comptes = (List<Utilisateur>) request.getAttribute("comptes"); %>

<div class="card">
    <div class="card-titre">
        <h2>Comptes utilisateurs</h2>
        <a class="btn" href="<%= ctx %>/utilisateurs?action=nouveau">Ajouter un utilisateur</a>
    </div>
    <div class="tableau">
    <table>
        <thead><tr><th>Nom</th><th>Email</th><th>Rôles</th><th>État</th><th></th></tr></thead>
        <tbody>
        <% for (Utilisateur u : comptes) {
               StringBuilder roles = new StringBuilder();
               for (String r : u.getRole().split(",")) {
                   if (roles.length() > 0) { roles.append(", "); }
                   roles.append(Util.libelleRole(r));
               }
        %>
            <tr class="<%= u.isActif() ? "" : "inactif" %>">
                <td><%= Util.h(u.getNomComplet()) %></td>
                <td><%= Util.h(u.getEmail()) %></td>
                <td><%= Util.h(roles.toString()) %></td>
                <td><%= u.isActif() ? "<span class=\"badge vert\">Actif</span>" : "<span class=\"badge gris\">Désactivé</span>" %></td>
                <td class="nombre">
                    <a href="<%= ctx %>/utilisateurs?action=modifier&id=<%= u.getIdUtilisateur() %>">Modifier</a>
                    <% if (u.getIdUtilisateur() != uCourant.getIdUtilisateur()) { %>
                    <form method="post" action="<%= ctx %>/utilisateurs">
                        <input type="hidden" name="action" value="<%= u.isActif() ? "desactiver" : "activer" %>">
                        <input type="hidden" name="id" value="<%= u.getIdUtilisateur() %>">
                        <button type="submit" class="btn btn-clair btn-petit"><%= u.isActif() ? "Désactiver" : "Réactiver" %></button>
                    </form>
                    <% } %>
                </td>
            </tr>
        <% } %>
        </tbody>
    </table>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
