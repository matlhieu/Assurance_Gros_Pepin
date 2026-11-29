<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <title>Garanties – Assurance Gros Pépin</title>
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
                        <h1 class="gp-titre">Garanties</h1>
                        <p class="gp-sous-titre">Gérez les garanties disponibles pour les contrats d'assurance.</p>
                    </div>
                    <div class="gp-bandeau-actions">
                        <a href="${pageContext.request.contextPath}/admin/garanties?action=form" class="gp-bouton">
                            <svg viewBox="0 0 24 24"><path d="M12 5v14M5 12h14"/></svg>
                            Nouvelle garantie
                        </a>
                    </div>
                </div>
            </div>
        </section>

        <div class="gp-conteneur gp-contenu">
            <%@ include file="/WEB-INF/views/commun/flash.jspf" %>

            <div class="gp-carte">
                <c:choose>
                    <c:when test="${empty garanties}">
                        <div class="gp-vide">
                            <p class="gp-vide-titre">Aucune garantie</p>
                            <p>Aucune garantie n'est encore enregistrée.</p>
                            <a href="${pageContext.request.contextPath}/admin/garanties?action=form" class="gp-bouton">Ajouter une garantie</a>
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
                                        <th class="gp-actions"><span class="gp-visuellement-cache">Actions</span></th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="g" items="${garanties}">
                                        <tr>
                                            <td class="gp-ref">#${g.idGarantie}</td>
                                            <td><strong><c:out value="${g.nom}"/></strong></td>
                                            <td><c:out value="${g.description}"/></td>
                                            <td class="gp-actions">
                                                <a href="${pageContext.request.contextPath}/admin/garanties?action=form&id=${g.idGarantie}" class="gp-lien">Modifier</a>
                                                <a href="${pageContext.request.contextPath}/admin/garanties?action=delete&id=${g.idGarantie}"
                                                   class="gp-lien gp-lien-danger"
                                                   onclick="return confirm('Supprimer la garantie ${fn:escapeXml(g.nom)} ?');">Supprimer</a>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </main>

    <%@ include file="/WEB-INF/footer.jspf" %>
</body>
</html>
