package com.yolen.common.core.util;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 树形结构工具类（菜单树、部门树等）
 */
@Slf4j
public class TreeUtils {

    /**
     * 构建树形结构
     *
     * @param allNodes 所有节点列表
     * @param rootId   根节点ID
     * @param <T>      节点类型
     * @return 树形结构列表
     */
    public static <T extends TreeNode> List<T> buildTree(List<T> allNodes, Object rootId) {
        if (allNodes == null || allNodes.isEmpty()) {
            return new ArrayList<>();
        }

        // 找到所有根节点
        List<T> rootNodes = allNodes.stream()
                .filter(node -> rootId.equals(node.getParentId()))
                .collect(Collectors.toList());

        // 为每个根节点构建子树
        for (T rootNode : rootNodes) {
            buildChildren(rootNode, allNodes);
        }

        return rootNodes;
    }

    /**
     * 递归构建子节点
     *
     * @param parentNode 父节点
     * @param allNodes   所有节点
     * @param <T>        节点类型
     */
    private static <T extends TreeNode> void buildChildren(T parentNode, List<T> allNodes) {
        List<T> children = allNodes.stream()
                .filter(node -> parentNode.getId().equals(node.getParentId()))
                .collect(Collectors.toList());

        if (!children.isEmpty()) {
            parentNode.setChildren(children);
            for (T child : children) {
                buildChildren(child, allNodes);
            }
        }
    }

    /**
     * 获取树中某个节点的路径
     *
     * @param allNodes 所有节点
     * @param targetId 目标节点ID
     * @param <T>      节点类型
     * @return 节点路径（从根到目标）
     */
    public static <T extends TreeNode> List<T> getNodePath(List<T> allNodes, Object targetId) {
        List<T> path = new ArrayList<>();
        findNodePath(allNodes, targetId, path);
        return path;
    }

    /**
     * 递归查找节点路径
     *
     * @param nodes    当前层级节点
     * @param targetId 目标ID
     * @param path     路径集合
     * @param <T>      节点类型
     * @return 是否找到
     */
    @SuppressWarnings("unchecked")
    private static <T extends TreeNode> boolean findNodePath(List<T> nodes, Object targetId, List<T> path) {
        if (nodes == null || nodes.isEmpty()) {
            return false;
        }

        for (T node : nodes) {
            path.add(node);

            if (node.getId().equals(targetId)) {
                return true;
            }

            if (node.getChildren() != null && !node.getChildren().isEmpty()) {
                List<T> children = (List<T>) node.getChildren();
                if (findNodePath(children, targetId, path)) {
                    return true;
                }
            }

            path.remove(path.size() - 1);
        }

        return false;
    }

    /**
     * 计算树的深度
     *
     * @param nodes 节点列表
     * @param <T>   节点类型
     * @return 树的深度
     */
    public static <T extends TreeNode> int getTreeDepth(List<T> nodes) {
        if (nodes == null || nodes.isEmpty()) {
            return 0;
        }

        int maxDepth = 0;
        for (T node : nodes) {
            int depth = getNodeDepth(node);
            maxDepth = Math.max(maxDepth, depth);
        }

        return maxDepth;
    }

    /**
     * 获取节点深度
     *
     * @param node 节点
     * @param <T>  节点类型
     * @return 节点深度
     */
    @SuppressWarnings("unchecked")
    private static <T extends TreeNode> int getNodeDepth(T node) {
        if (node.getChildren() == null || node.getChildren().isEmpty()) {
            return 1;
        }

        int maxChildDepth = 0;
        List<T> children = (List<T>) node.getChildren();
        for (T child : children) {
            int depth = getNodeDepth(child);
            maxChildDepth = Math.max(maxChildDepth, depth);
        }

        return maxChildDepth + 1;
    }

    /**
     * 树节点基类
     */
    @Data
    public static class TreeNode {
        /** 节点ID */
        private Object id;

        /** 父节点ID */
        private Object parentId;

        /** 子节点列表 */
        private List<? extends TreeNode> children;
    }
}
