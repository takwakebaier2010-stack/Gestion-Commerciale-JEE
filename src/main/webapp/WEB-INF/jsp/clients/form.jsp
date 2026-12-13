<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>
<jsp:useBean id="client" class="tn.isgt.model.Client" scope="request" />

<div class="card">
    <form method="post" action="<%= ctx %>/clients">
        <input type="hidden" name="action" value="enregistrer">
        <input type="hidden" name="id" value="<jsp:getProperty name="client" property="idClient" />">

        <div class="grille">
            <div class="large">
                <label for="raisonSociale">Raison sociale ou nom *</label>
                <input type="text" id="raisonSociale" name="raisonSociale" value="<%= Util.h(client.getRaisonSociale()) %>" maxlength="100" required>
            </div>
            <div class="large">
                <label for="adresse">Adresse</label>
                <input type="text" id="adresse" name="adresse" value="<%= Util.h(client.getAdresse()) %>" maxlength="200">
            </div>
            <div>
                <label for="telephone">Téléphone</label>
                <input type="text" id="telephone" name="telephone" value="<%= Util.h(client.getTelephone()) %>" maxlength="20">
            </div>
            <div>
                <label for="email">Email</label>
                <input type="text" id="email" name="email" value="<%= Util.h(client.getEmail()) %>" maxlength="100">
            </div>
            <div>
                <label for="identifiantFiscal">Identifiant fiscal</label>
                <input type="text" id="identifiantFiscal" name="identifiantFiscal" value="<%= Util.h(client.getIdentifiantFiscal()) %>" maxlength="30">
                <div class="aide">Pour les clients professionnels (facultatif).</div>
            </div>
        </div>

        <div class="actions" style="margin-top:20px">
            <button type="submit" class="btn">Enregistrer</button>
            <a class="btn btn-clair" href="<%= ctx %>/clients">Annuler</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
