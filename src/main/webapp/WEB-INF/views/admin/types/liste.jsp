<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <title>Types d'assurance – Assurance Gros Pépin</title>
    <%@ include file="/WEB-INF/views/commun/head.jspf" %>
</head>
<body>
    <%@ include file="/WEB-INF/header.jspf" %>

    <main class="gp-page">
        <section class="gp-bandeau">
            <div class="gp-conteneur">
                <div class="gp-bandeau-ligne">
                    <div>
                        <p class="gp-surtitre">Administration</p>
                        <h1 class="gp-titre">Types d'assurance</h1>
                        <p class="gp-sous-titre">Gérez les offres et leurs prix de base.</p>
                    </div>
                    <div class="gp-bandeau-actions">
                        <a href="${pageContext.request.contextPath}/admin/types?action=form" class="gp-bouton">
                            <svg viewBox="0 0 24 24"><path d="M12 5v14M5 12h14"/></svg>
                            Ajouter un type
                        </a>
                    </div>
                </div>
            </div>
        </section>

        <div class="gp-conteneur gp-contenu">
            <div class="gp-carte">
                <c:choose>
                    <c:when test="${empty types}">
                        <div class="gp-vide">
                            <p class="gp-vide-titre">Aucun type d'assurance</p>
                            <p>Aucun type d'assurance n'est enregistré pour le moment.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="gp-tableau-boite">
                            <table class="gp-tableau">
                                <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>Nom</th>
                                        <th>Description</th>
                                        <th class="gp-num">Prix de base</th>
                                        <th class="gp-actions"><span class="gp-visuellement-cache">Actions</span></th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="type" items="${types}">
                                        <tr>
                                            <td>${type.idTypeAssurance}</td>
                                            <td><span class="gp-ref">${type.nom}</span></td>
                                            <td>${type.description}</td>
                                            <td class="gp-num">${type.prixBase} €</td>
                                            <td class="gp-actions">
                                                <a href="${pageContext.request.contextPath}/admin/types?action=form&id=${type.idTypeAssurance}" class="gp-lien">Modifier</a>
                                                <a href="${pageContext.request.contextPath}/admin/types?action=delete&id=${type.idTypeAssurance}"
                                                   class="gp-lien gp-lien-danger"
                                                   onclick="return confirm('Voulez-vous vraiment supprimer ce type d\'assurance ?');">Supprimer</a>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <p>
                <a href="${pageContext.request.contextPath}/index.jsp" class="gp-bouton-contour gp-petit">Retour à l'accueil</a>
            </p>
        </div>
    </main>

    <%@ include file="/WEB-INF/footer.jspf" %>
</body>
</html>
