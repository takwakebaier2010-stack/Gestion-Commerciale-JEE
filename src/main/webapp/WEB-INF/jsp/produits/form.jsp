<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/include/entete.jspf" %>
<jsp:useBean id="produit" class="tn.isgt.model.Produit" scope="request" />
<%
    BigDecimal prix = produit.getPrixHt() == null ? BigDecimal.ZERO : produit.getPrixHt();
    String tva = produit.getTauxTva() == null ? "19" : produit.getTauxTva().stripTrailingZeros().toPlainString();
%>

<div class="card">
    <form method="post" action="<%= ctx %>/produits">
        <input type="hidden" name="action" value="enregistrer">
        <input type="hidden" name="id" value="<jsp:getProperty name="produit" property="idProduit" />">

        <div class="grille">
            <div>
                <label for="reference">Référence *</label>
                <input type="text" id="reference" name="reference" value="<%= Util.h(produit.getReference()) %>" maxlength="30" required>
            </div>
            <div class="large">
                <label for="designation">Désignation *</label>
                <input type="text" id="designation" name="designation" value="<%= Util.h(produit.getDesignation()) %>" maxlength="150" required>
            </div>
            <div>
                <label for="prixHt">Prix unitaire HT (DT) *</label>
                <input type="text" id="prixHt" name="prixHt" value="<%= prix.toPlainString() %>" required>
            </div>
            <div>
                <label for="tauxTva">Taux de TVA (%) *</label>
                <input type="text" id="tauxTva" name="tauxTva" value="<%= tva %>" required>
                <div class="aide">Exemples : 19, 13 ou 7.</div>
            </div>
            <div>
                <label for="quantiteStock">Quantité en stock *</label>
                <input type="number" id="quantiteStock" name="quantiteStock" value="<%= produit.getQuantiteStock() %>" required>
            </div>
        </div>

        <div class="actions" style="margin-top:20px">
            <button type="submit" class="btn">Enregistrer</button>
            <a class="btn btn-clair" href="<%= ctx %>/produits">Annuler</a>
        </div>
    </form>
</div>

<%@ include file="/WEB-INF/jsp/include/pied.jspf" %>
