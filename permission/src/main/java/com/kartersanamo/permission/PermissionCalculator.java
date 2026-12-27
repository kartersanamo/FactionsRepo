package com.kartersanamo.permission;

import com.kartersanamo.rank.RankAPI;

import java.util.*;

public final class PermissionCalculator {

    private final PermissionStore store;

    PermissionCalculator(PermissionStore store) {
        this.store = store;
    }

    private static PermissionCheck applyRank(
            PermissionCheck current,
            String rankId,
            Map<String, Boolean> nodes,
            String permission
    ) {
        PermissionCheck result = current;
        if (nodes.containsKey("*")) {
            result = new PermissionCheck(nodes.get("*"), rankId, "*");
        }

        List<String> wildcards = new ArrayList<>();
        for (String node : nodes.keySet()) {
            if (node.endsWith(".*") && matchesWildcard(node, permission)) {
                wildcards.add(node);
            }
        }
        wildcards.sort(Comparator.comparingInt(String::length));
        for (String wildcard : wildcards) {
            result = new PermissionCheck(nodes.get(wildcard), rankId, wildcard);
        }

        if (nodes.containsKey(permission)) {
            result = new PermissionCheck(nodes.get(permission), rankId, permission);
        }
        return result;
    }

    static boolean matchesWildcard(String wildcard, String permission) {
        if (wildcard == null || permission == null || !wildcard.endsWith(".*")) {
            return false;
        }
        String prefix = wildcard.substring(0, wildcard.length() - 2);
        return permission.equals(prefix) || permission.startsWith(prefix + ".");
    }

    static String normalize(String permission) {
        if (permission == null) {
            return null;
        }
        String node = permission.trim().toLowerCase(Locale.ROOT);
        return node.isEmpty() ? null : node;
    }

    public static boolean validNode(String permission) {
        String node = normalize(permission);
        if (node == null || node.length() > 191) {
            return false;
        }
        if (node.equals("*")) {
            return true;
        }
        String body = node.endsWith(".*") ? node.substring(0, node.length() - 2) : node;
        if (body.isEmpty() || body.contains("*")) {
            return false;
        }
        for (int i = 0; i < body.length(); i++) {
            char character = body.charAt(i);
            boolean allowed = (character >= 'a' && character <= 'z')
                    || (character >= '0' && character <= '9')
                    || character == '.'
                    || character == '_'
                    || character == '-';
            if (!allowed) {
                return false;
            }
        }
        return !body.startsWith(".") && !body.endsWith(".") && !body.contains("..");
    }

    PermissionCheck checkRank(String rankId, String permission) {
        String node = normalize(permission);
        if (node == null) {
            return PermissionCheck.unset();
        }

        PermissionCheck result = PermissionCheck.unset();
        for (String rank : RankAPI.inheritChain(rankId)) {
            result = applyRank(result, rank, store.nodes(rank), node);
        }
        return result;
    }

    Map<String, Boolean> effectiveNodes(String rankId) {
        java.util.LinkedHashMap<String, Boolean> merged = new java.util.LinkedHashMap<>();
        for (String rank : RankAPI.inheritChain(rankId)) {
            merged.putAll(store.nodes(rank));
        }
        return merged;
    }
}
