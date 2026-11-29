<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <title>${empty garantie ? 'Nouvelle garantie' : 'Modifier la garantie'} – Assurance Gros Pépin</title>
    <%@ include file="/WEB-INF/views/commun/head.jspf" %>
</head>
<body>
    <%@ include file="/WEB-INF/header.jspf" %>

    <main class="gp-page">
        <section class="gp-bandeau">
            <div class="gp-conteneur">
                <ol class="gp-fil">
                    <li><a href="${pageContext.request.contextPath}/admin/garanties?action=list">Garanties</a></li>
                    <li>${empty garantie ? 'Nouvelle garantie' : 'Modifier'}</li>
                </ol>
                <div class="gp-bandeau-ligne">
                    <div>
                        <h1 class="gp-titre">${empty garantie ? 'Ajouter une garantie' : 'Modifier la garantie'}</h1>
                        <p class="gp-sous-titre">Renseignez le nom et le descriptif de la garantie.</p>
                    </div>
                </div>
            </div>
        </section>

        <div class="gp-conteneur gp-contenu">
            <form action="${pageContext.request.contextPath}/admin/garanties" method="post" class="gp-carte">
                <c:if test="${not empty garantie}">
                    <input type="hidden" name="id" value="${garantie.idGarantie}">
                </c:if>
                <input type="hidden" name="action" value="save">

                <div class="gp-form-section">
                    <div class="gp-champ">
                        <label for="nom">Nom de la garantie</label>
                        <input type="text" id="nom" name="nom" maxlength="50" required value="<c:out value='${garantie.nom}'/>">
                    </div>
                    <div class="gp-champ">
                        <label for="description">Description</label>
                        <textarea id="description" name="description" rows="4"><c:out value="${garantie.description}"/></textarea>
                    </div>
                </div>

                <div class="gp-form-actions">
                    <a href="${pageContext.request.contextPath}/admin/garanties?action=list" class="gp-bouton-contour">Annuler</a>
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
