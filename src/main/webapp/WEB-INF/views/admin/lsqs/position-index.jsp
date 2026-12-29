<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="tags" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
</head>
<body>
<div class="row search-form-default">
    <div class="col-md-12">
        <form method="get" class="form-inline form-validation form-search form-search-init control-label-sm"
              data-grid-search="#grid-lsqs-position-index">
            <div class="form-group">
                <div class="controls controls-clearfix">
                    <input type="text" name="search['CN_name']" class="form-control input-xlarge" placeholder="位置名称...">
                </div>
            </div>
            <div class="form-group search-group-btn">
                <button class="btn green" type="submmit">
                    <i class="m-icon-swapright m-icon-white"></i>&nbsp; 查&nbsp;询
                </button>
                <button class="btn default" type="reset">
                    <i class="fa fa-undo"></i>&nbsp; 重&nbsp;置
                </button>
            </div>
        </form>
    </div>
</div>
<div class="row">
    <div class="col-md-12">
        <table id="grid-lsqs-position-index"></table>
    </div>
</div>

<script type="text/javascript">
    $(function () {
        $("#grid-lsqs-position-index").data("gridOptions", {
            url: WEB_ROOT + '/admin/lsqs/position/list',
            colModel: [{
                label: '流水号',
                name: 'id',
                hidden: true
            }, {
                label: '位置名称',
                name: 'name',
                width: 255,
                align: 'center',
                editable: true
            }, {
                label: 'x',
                name: 'x',
                editable: true,
                align: 'center'
            }, {
                label: 'y',
                name: 'y',
                editable: true,
                align: 'center'
            }, {
                label: '边框图层',
                index: 'borderLayer.layerName',
                name: 'borderLayerStr',
                editable: true,
                align: 'center'
            }, {
                label: '遮盖图层',
                index: 'coverLayer.layerName',
                name: 'coverLayerStr',
                editable: true,
                align: 'center'
            }, {
                label: '禁用标识',
                name: 'disabled',
                formatter: 'checkbox',
                editable: true,
                defaultValue: false
            }],
            editurl: WEB_ROOT + '/admin/lsqs/position/edit',
            editrulesurl: WEB_ROOT + '/admin/util/validate?clazz=${clazz}',
            delurl: WEB_ROOT + '/admin/lsqs/position/delete',
        });
    });
</script>
</body>
</html>
