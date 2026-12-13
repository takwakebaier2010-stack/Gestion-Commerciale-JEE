<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>
<%
    List<Client> clients = (List<Client>) request.getAttribute("clients");
    String dateJour = (String) request.getAttribute("dateJour");
%>

<div class="card">
    <p style="margin-top:0" class="aide">Choisissez le client et la date. Vous ajouterez les produits à l'étape suivante.</p>
    <form method="post" action="<%= ctx %>/commandes">
        <input type="hidden" name="action" value="creer">
        <div class="grille" style="max-width:640px">
            <div>
                <label for="idClient">Client *</label>
                <select id="idClient" name="idClient" required>
                    <option value="">-- Choisir un client --</option>
                    <% for (Client c : clients) { %>
                        <option value="<%= c.getIdClient() %>"><%= Util.h(c.getRaisonSociale()) %></option>
                    <% } %>
                </select>
                <% if (clients.isEmpty()) { %><div class="aide">Aucun client actif : ajoutez d'abord un client.</div><% } %>
            </div>
            <div>
                <label for="date">Date de la commande *</label>
                <input type="date" id="date" name="date" value="<%= dateJour %>" required>
            </div>
        </div>
        <div class="actions" style="margin-top:20px">
            <button type="submit" class="btn">Créer la commande</button>
            <a class="btn btn-clair" href="<%= ctx %>/commandes">Annuler</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
