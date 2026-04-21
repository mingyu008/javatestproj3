package com.example;

import com.microsoft.playwright.*;
import java.nio.file.Paths;

public class SankeyGenerator {
    public static void main(String[] args) {
        try (Playwright playwright = Playwright.create()) {
            Browser browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(true));
            Page page = browser.newPage();

            // Minimal HTML structure with D3 and D3-Sankey plugin
            String htmlContent = """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="utf-8">
                    <script src="https://d3js.org/d3.v7.min.js"></script>
                    <script src="https://unpkg.com/d3-sankey@0.12.3/dist/d3-sankey.min.js"></script>
                    <style>
                        #sankey_diagram {
                            background-color: white;
                            padding: 20px;
                        }
                    </style>
                </head>
                <body>
                    <div id="sankey_diagram"></div>
                </body>
                </html>
                """;

            page.setContent(htmlContent);

            // JavaScript to draw the Sankey diagram
            String jsCode = """
                const margin = {top: 10, right: 10, bottom: 10, left: 10};
                const width = 800 - margin.left - margin.right;
                const height = 500 - margin.top - margin.bottom;

                const svg = d3.select("#sankey_diagram").append("svg")
                    .attr("width", width + margin.left + margin.right)
                    .attr("height", height + margin.top + margin.bottom)
                  .append("g")
                    .attr("transform", `translate(${margin.left},${margin.top})`);

                const color = d3.scaleOrdinal(d3.schemeCategory10);

                const sankey = d3.sankey()
                    .nodeWidth(36)
                    .nodePadding(40)
                    .size([width, height]);

                const data = {
                  nodes: [
                    {name: "Source A"}, {name: "Source B"}, {name: "Source C"},
                    {name: "Internal 1"}, {name: "Internal 2"},
                    {name: "Target X"}, {name: "Target Y"}
                  ],
                  links: [
                    {source: 0, target: 3, value: 10},
                    {source: 1, target: 3, value: 15},
                    {source: 2, target: 4, value: 20},
                    {source: 3, target: 5, value: 15},
                    {source: 3, target: 6, value: 10},
                    {source: 4, target: 6, value: 20}
                  ]
                };

                const graph = sankey(data);

                // Add links
                svg.append("g")
                    .attr("fill", "none")
                    .attr("stroke", "#000")
                    .attr("stroke-opacity", 0.2)
                  .selectAll("path")
                  .data(graph.links)
                  .join("path")
                    .attr("d", d3.sankeyLinkHorizontal())
                    .attr("stroke-width", d => Math.max(1, d.width))
                    .style("stroke", d => color(d.source.name));

                // Add nodes
                const node = svg.append("g")
                  .selectAll("g")
                  .data(graph.nodes)
                  .join("g");

                node.append("rect")
                    .attr("x", d => d.x0)
                    .attr("y", d => d.y0)
                    .attr("height", d => d.y1 - d.y0)
                    .attr("width", d => d.x1 - d.x0)
                    .attr("fill", d => color(d.name))
                    .attr("stroke", "#000");

                // Add labels
                node.append("text")
                    .attr("x", d => d.x0 < width / 2 ? d.x1 + 6 : d.x0 - 6)
                    .attr("y", d => (d.y1 + d.y0) / 2)
                    .attr("dy", "0.35em")
                    .attr("text-anchor", d => d.x0 < width / 2 ? "start" : "end")
                    .text(d => d.name)
                    .style("font-size", "14px")
                    .style("font-family", "Arial");
                """;

            page.evaluate(jsCode);

            // Take a screenshot of the diagram div
            Locator locator = page.locator("#sankey_diagram");
            locator.screenshot(new Locator.ScreenshotOptions().setPath(Paths.get("sankey_diagram.png")));

            System.out.println("Sankey diagram image generated: sankey_diagram.png");

            browser.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
