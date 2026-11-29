<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="fr.grouped.projet_assurance.util.WebUtil" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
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
                        <p class="gp-sous-titre">Gérez les produits d'assurance proposés et leurs tarifs de base.</p>
                    </div>
                    <div class="gp-bandeau-actions">
                        <a href="${pageContext.request.contextPath}/admin/types?action=form" class="gp-bouton">
                            <svg viewBox="0 0 24 24"><path d="M12 5v14M5 12h14"/></svg>
                            Nouveau type
                        </a>
                    </div>
                </div>
            </div>
        </section>

        <div class="gp-conteneur gp-contenu">
            <%@ include file="/WEB-INF/views/commun/flash.jspf" %>

            <div class="gp-carte">
                <c:choose>
                    <c:when test="${empty types}">
                        <div class="gp-vide">
                            <p class="gp-vide-titre">Aucun type d'assurance</p>
                            <p>Aucun type d'assurance n'est encore enregistré.</p>
                            <a href="${pageContext.request.contextPath}/admin/types?action=form" class="gp-bouton">Ajouter un type</a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="gp-tableau-boite">
                            <table class="gp-tableau">
                                <thead>
                                    <tr>
                                        <th>Type d'assurance</th>
                                        <th>Description</th>
                                        <th class="gp-num">Prix de base</th>
                                        <th class="gp-actions"><span class="gp-visuellement-cache">Actions</span></th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="type" items="${types}">
                                        <tr>
                                            <td>
                                                <div style="display:flex;align-items:center;gap:12px">
                                                    <c:set var="nomType" value="${type.nom}"/>
                                                    <span class="gp-icone" style="width:38px;height:38px"><%@ include file="/WEB-INF/views/commun/icone-assurance.jspf" %></span>
                                                    <div>
                                                        <span class="gp-ref"><c:out value="${type.nom}"/></span>
                                                        <small>#${type.idTypeAssurance}</small>
                                                    </div>
                                                </div>
                                            </td>
                                            <td><c:out value="${type.description}"/></td>
                                            <td class="gp-num">${WebUtil.euros(type.prixBase)}</td>
                                            <td class="gp-actions">
                                                <a href="${pageContext.request.contextPath}/admin/types?action=form&id=${type.idTypeAssurance}" class="gp-lien">Modifier</a>
                                                <a href="${pageContext.request.contextPath}/admin/types?action=delete&id=${type.idTypeAssurance}"
                                                   class="gp-lien gp-lien-danger"
                                                   onclick="return confirm('Supprimer le type ${fn:escapeXml(type.nom)} ?');">Supprimer</a>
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
