package com.bola;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.RuleContext;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

/**
 * Generador de árboles sintácticos en formato vectorial SVG.
 * Requisito de la Fase 3 del Proyecto (Lenguajes y Autómatas 2).
 */
public class SvgTreeGenerator {

    private static class LayoutNode {
        String label;
        boolean isTerminal;
        List<LayoutNode> children = new ArrayList<>();
        double x, y;
        double subtreeWidth;
    }

    public static void exportToSvg(ParseTree root, Parser parser, String outputPath) throws IOException {
        LayoutNode layoutRoot = buildLayoutTree(root, parser);
        calculateSubtreeWidths(layoutRoot);
        assignCoordinates(layoutRoot, 40, 40);

        double maxX = getMaxX(layoutRoot) + 60;
        double maxY = getMaxY(layoutRoot) + 60;

        StringBuilder svg = new StringBuilder();
        svg.append(String.format(
            "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"%.0f\" height=\"%.0f\" viewBox=\"0 0 %.0f %.0f\">\n",
            maxX, maxY, maxX, maxY
        ));
        svg.append("  <defs>\n");
        svg.append("    <style>\n");
        svg.append("      .line { stroke: #6366f1; stroke-width: 1.5; }\n");
        svg.append("      .rule-box { fill: #1e1b4b; stroke: #818cf8; stroke-width: 1.5; rx: 8; }\n");
        svg.append("      .term-box { fill: #064e3b; stroke: #34d399; stroke-width: 1.5; rx: 8; }\n");
        svg.append("      .rule-text { fill: #e0e7ff; font-family: monospace; font-size: 12px; text-anchor: middle; dominant-baseline: middle; font-weight: bold; }\n");
        svg.append("      .term-text { fill: #a7f3d0; font-family: monospace; font-size: 11px; text-anchor: middle; dominant-baseline: middle; }\n");
        svg.append("    </style>\n");
        svg.append("  </defs>\n");
        svg.append("  <rect width=\"100%\" height=\"100%\" fill=\"#0f172a\"/>\n");

        // Dibujar aristas
        drawEdges(svg, layoutRoot);

        // Dibujar nodos
        drawNodes(svg, layoutRoot);

        svg.append("</svg>\n");

        try (FileWriter writer = new FileWriter(outputPath, StandardCharsets.UTF_8)) {
            writer.write(svg.toString());
        }
    }

    private static LayoutNode buildLayoutTree(ParseTree tree, Parser parser) {
        LayoutNode node = new LayoutNode();
        if (tree instanceof TerminalNode) {
            node.isTerminal = true;
            String text = tree.getText();
            if (text.equals("<EOF>")) {
                node.label = "EOF";
            } else {
                node.label = escapeXml(text);
            }
        } else if (tree instanceof RuleContext) {
            node.isTerminal = false;
            int ruleIndex = ((RuleContext) tree).getRuleIndex();
            node.label = parser.getRuleNames()[ruleIndex];
            for (int i = 0; i < tree.getChildCount(); i++) {
                node.children.add(buildLayoutTree(tree.getChild(i), parser));
            }
        }
        return node;
    }

    private static void calculateSubtreeWidths(LayoutNode node) {
        double nodeWidth = Math.max(70, node.label.length() * 8.5 + 20);
        if (node.children.isEmpty()) {
            node.subtreeWidth = nodeWidth + 15;
        } else {
            double totalChildWidth = 0;
            for (LayoutNode child : node.children) {
                calculateSubtreeWidths(child);
                totalChildWidth += child.subtreeWidth;
            }
            node.subtreeWidth = Math.max(nodeWidth + 15, totalChildWidth);
        }
    }

    private static void assignCoordinates(LayoutNode node, double currentX, double currentY) {
        node.x = currentX + node.subtreeWidth / 2.0;
        node.y = currentY;

        double childX = currentX;
        for (LayoutNode child : node.children) {
            assignCoordinates(child, childX, currentY + 65);
            childX += child.subtreeWidth;
        }
    }

    private static void drawEdges(StringBuilder svg, LayoutNode node) {
        for (LayoutNode child : node.children) {
            svg.append(String.format(
                "  <path class=\"line\" d=\"M %.1f %.1f C %.1f %.1f, %.1f %.1f, %.1f %.1f\" />\n",
                node.x, node.y + 14,
                node.x, (node.y + child.y) / 2.0,
                child.x, (node.y + child.y) / 2.0,
                child.x, child.y - 14
            ));
            drawEdges(svg, child);
        }
    }

    private static void drawNodes(StringBuilder svg, LayoutNode node) {
        double w = Math.max(60, node.label.length() * 8.0 + 16);
        double h = 26;
        double rx = node.x - w / 2.0;
        double ry = node.y - h / 2.0;

        String boxClass = node.isTerminal ? "term-box" : "rule-box";
        String textClass = node.isTerminal ? "term-text" : "rule-text";

        svg.append(String.format("  <rect class=\"%s\" x=\"%.1f\" y=\"%.1f\" width=\"%.1f\" height=\"%.1f\" />\n",
            boxClass, rx, ry, w, h));
        svg.append(String.format("  <text class=\"%s\" x=\"%.1f\" y=\"%.1f\">%s</text>\n",
            textClass, node.x, node.y, node.label));

        for (LayoutNode child : node.children) {
            drawNodes(svg, child);
        }
    }

    private static double getMaxX(LayoutNode node) {
        double max = node.x + node.subtreeWidth / 2.0;
        for (LayoutNode child : node.children) {
            max = Math.max(max, getMaxX(child));
        }
        return max;
    }

    private static double getMaxY(LayoutNode node) {
        double max = node.y;
        for (LayoutNode child : node.children) {
            max = Math.max(max, getMaxY(child));
        }
        return max;
    }

    private static String escapeXml(String text) {
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&apos;");
    }
}
