<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="home" scope="request"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>茶隐 CHAYIN · 会员点单</title>
    <link rel="stylesheet" href="${ctx}/css/style.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<section class="hero">
    <div class="wrap hero-inner">
        <p class="hero-kicker">ORIENTAL TEA · 东方新茶饮</p>
        <h1>一杯茶，<br>留一段闲。</h1>
        <p class="hero-desc">
            鲜奶与原叶的相逢，是东方最温柔的味道。选好茶饮加入杯袋，提交订单后可到店取茶；
            每消费 1 元即赠 1 积分，积分可在积分商城兑换好茶。
        </p>
        <div class="hero-actions">
            <a class="btn btn-primary" href="#menu">开始点单</a>
            <a class="btn btn-ghost" href="${ctx}/points.action">积分兑好茶</a>
        </div>
        <div class="hero-stats">
            <div><b>${fn:length(products)}</b><span>在售茶饮</span></div>
            <div><b>3</b><span>茶系分类</span></div>
            <div><b>1 : 1</b><span>消费即积分</span></div>
        </div>
    </div>
</section>

<section class="section" id="menu">
    <div class="wrap">
        <div class="section-head">
            <h2>今日茶单</h2>
            <p>鲜奶茶 · 果茶 · 纯茶　按口味慢慢挑</p>
        </div>

        <div class="tabs">
            <a class="tab ${empty category ? 'on' : ''}" href="${ctx}/index.action">全部</a>
            <c:forEach var="c" items="${categories}">
                <a class="tab ${category eq c ? 'on' : ''}" href="${ctx}/index.action?category=${c}">${c}</a>
            </c:forEach>
        </div>

        <c:forEach var="c" items="${categories}">
            <c:if test="${empty category or category eq c}">
                <div class="menu-group">
                    <h3 class="group-title">
                            ${c}
                        <span>${c eq '鲜奶茶' ? 'MILK TEA' : (c eq '果茶' ? 'FRUIT TEA' : 'PURE TEA')}</span>
                    </h3>

                    <div class="grid-products">
                        <c:forEach var="p" items="${products}">
                            <c:if test="${p.category eq c}">
                                <article class="product-card">
                                    <div class="cover ${p.coverClass}">
                                        <c:choose>
                                            <c:when test="${not empty p.image}">
                                                <img src="${p.image}" alt="${p.name}">
                                            </c:when>
                                            <c:otherwise>
                                                <span class="cover-char">${fn:substring(p.name, 0, 1)}</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                    <div class="product-body">
                                        <h4>${p.name}</h4>
                                        <p class="desc">${empty p.description ? '门店招牌茶饮' : p.description}</p>
                                        <p class="price-line">已售 ${p.sales} 杯 · 兑换需 ${p.pointsPrice} 积分</p>
                                        <div class="product-foot">
                                            <span class="price"><i>¥</i>${p.price}</span>
                                            <form class="inline-form" action="${ctx}/cartAdd.action" method="post">
                                                <input type="hidden" name="productId" value="${p.id}">
                                                <input type="hidden" name="qty" value="1">
                                                <button class="btn btn-primary btn-sm" type="submit">加入杯袋</button>
                                            </form>
                                        </div>
                                    </div>
                                </article>
                            </c:if>
                        </c:forEach>
                    </div>
                </div>
            </c:if>
        </c:forEach>

        <c:if test="${empty products}">
            <div class="empty">
                <p class="empty-mark">余</p>
                <h3>这个茶系暂时售罄</h3>
                <p>换个口味试试，其他茶单同样值得一喝</p>
                <a class="btn btn-ghost" href="${ctx}/index.action">看全部茶单</a>
            </div>
        </c:if>
    </div>
</section>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
</body>
</html>
