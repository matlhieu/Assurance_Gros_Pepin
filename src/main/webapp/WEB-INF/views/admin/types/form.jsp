<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <title>${empty type ? 'Nouveau' : 'Modifier'} type d'assurance – Assurance Gros Pépin</title>
    <%@ include file="/WEB-INF/views/commun/head.jspf" %>
</head>
<body>
    <%@ include file="/WEB-INF/header.jspf" %>

    <main class="gp-page">
        <section class="gp-bandeau">
            <div class="gp-conteneur">
                <ol class="gp-fil">
                    <li><a href="${pageContext.request.contextPath}/admin/types">Types d'assurance</a></li>
                    <li>${empty type ? 'Nouveau type' : 'Modification'}</li>
                </ol>
                <div class="gp-bandeau-ligne">
                    <div>
                        <h1 class="gp-titre">${empty type ? 'Ajouter un type d\'assurance' : 'Modifier le type d\'assurance'}</h1>
                        <p class="gp-sous-titre">Renseignez le nom, la description et le prix de base de l'offre.</p>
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
                    <h2 class="gp-etape-titre"><span class="gp-etape-num">1</span> Informations du type</h2>
                    <p class="gp-etape-aide">Ces informations seront utilisées pour présenter l'offre d'assurance.</p>
                    <div class="gp-form-grille">
                        <div class="gp-champ">
                            <label for="nom">Nom du type</label>
                            <input type="text" id="nom" name="nom" value="${type.nom}" required>
                        </div>
                        <div class="gp-champ">
                            <label for="description">Description</label>
                            <textarea id="description" name="description" rows="4">${type.description}</textarea>
                        </div>
                        <div class="gp-champ gp-champ-montant">
                            <label for="prixBase">Prix de base (€)</label>
                            <input type="number" id="prixBase" name="prixBase" step="0.01" min="0" value="${type.prixBase}" required>
                        </div>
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
