<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>
<jsp:useBean id="compte" class="tn.isgt.model.Utilisateur" scope="request" />
<%
    boolean nouveau = compte.getIdUtilisateur() == 0;
    String[] tousRoles = {"ADMIN", "COMMERCIAL", "MAGASINIER", "COMPTABLE"};
%>

<div class="card">
    <form method="post" action="<%= ctx %>/utilisateurs">
        <input type="hidden" name="action" value="enregistrer">
        <input type="hidden" name="id" value="<jsp:getProperty name="compte" property="idUtilisateur" />">

        <div class="grille">
            <div>
                <label for="prenom">Prénom *</label>
                <input type="text" id="prenom" name="prenom" value="<%= Util.h(compte.getPrenom()) %>" maxlength="50" required>
            </div>
            <div>
                <label for="nom">Nom *</label>
                <input type="text" id="nom" name="nom" value="<%= Util.h(compte.getNom()) %>" maxlength="50" required>
            </div>
            <div>
                <label for="email">Email *</label>
                <input type="text" id="email" name="email" value="<%= Util.h(compte.getEmail()) %>" maxlength="100" required>
            </div>
            <div>
                <label for="motDePasse">Mot de passe <%= nouveau ? "*" : "" %></label>
                <input type="password" id="motDePasse" name="motDePasse" autocomplete="new-password" <%= nouveau ? "required" : "" %>>
                <div class="aide"><%= nouveau ? "6 caractères minimum." : "Laissez vide pour ne pas le changer." %></div>
            </div>
            <div class="large">
                <label>Rôles * (un utilisateur peut en cumuler plusieurs)</label>
                <div class="cases">
                    <% for (String r : tousRoles) { %>
                    <label><input type="checkbox" name="roles" value="<%= r %>" <%= compte.aRole(r) ? "checked" : "" %>> <%= Util.libelleRole(r) %></label>
                    <% } %>
                </div>
            </div>
            <div class="large">
                <div class="cases">
                    <label><input type="checkbox" name="actif" value="1" <%= compte.isActif() ? "checked" : "" %>> Compte actif</label>
                </div>
            </div>
        </div>

        <div class="actions" style="margin-top:20px">
            <button type="submit" class="btn">Enregistrer</button>
            <a class="btn btn-clair" href="<%= ctx %>/utilisateurs">Annuler</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
