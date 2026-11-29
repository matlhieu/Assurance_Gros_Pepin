<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <title>${empty type ? 'Nouveau type d\'assurance' : 'Modifier le type d\'assurance'} – Assurance Gros Pépin</title>
    <%@ include file="/WEB-INF/views/commun/head.jspf" %>
</head>
<body>
    <%@ include file="/WEB-INF/header.jspf" %>

    <main class="gp-page">
        <section class="gp-bandeau">
            <div class="gp-conteneur">
                <ol class="gp-fil">
                    <li><a href="${pageContext.request.contextPath}/admin/types?action=list">Types d'assurance</a></li>
                    <li>${empty type ? 'Nouveau type' : 'Modifier'}</li>
                </ol>
                <div class="gp-bandeau-ligne">
                    <div>
                        <h1 class="gp-titre">${empty type ? 'Ajouter un type d\'assurance' : 'Modifier le type d\'assurance'}</h1>
                        <p class="gp-sous-titre">Définissez le nom, la description et le tarif annuel de base.</p>
                    </div>
                </div>
            </div>
        </section>

        <div class="gp-conteneur gp-contenu">
            <form action="${pageContext.request.contextPath}/admin/types" method="post" class="gp-carte">
                <c:if test="${not empty type}">
                    <input type="hidden" name="id" value="${type.idTypeAssurance}">
                </c:if>
                <input type="hidden" name="action" value="save">

                <div class="gp-form-section">
                    <div class="gp-form-grille">
                        <div class="gp-champ">
                            <label for="nom">Nom du type</label>
                            <input type="text" id="nom" name="nom" maxlength="50" required value="<c:out value='${type.nom}'/>">
                        </div>
                        <div class="gp-champ">
                            <label for="prixBase">Prix de base (€ / an)</label>
                            <input type="number" id="prixBase" name="prixBase" step="0.01" min="0" required value="${type.prixBase}">
                        </div>
                    </div>
                    <div class="gp-champ">
                        <label for="description">Description</label>
                        <textarea id="description" name="description" rows="4"><c:out value="${type.description}"/></textarea>
                    </div>
                </div>

                <div class="gp-form-actions">
                    <a href="${pageContext.request.contextPath}/admin/types?action=list" class="gp-bouton-contour">Annuler</a>
                    <button type="submit" class="gp-bouton">
                        <svg viewBox="0 0 24 24"><path d="M5 12.5 10 17.5 19 7"/></svg>
                        Enregistrer
                    </button>
                </div>
            </form>
        </div>
    </main>

    <%@ include file="/WEB-INF/footer.jspf" %>
</body>
</html>
