package mop.java.jfx;

import java.util.HashMap;
import java.util.Map;

/** This product includes color specifications and designs
 * developed by Cynthia Brewer
 * (<a href="http://colorbrewer.org/">ColorBrewer</a>).
 * <br>
 * TODO: move to mop
 *
 * @author palisades dot lakes at gmail dot com
 * @version 2026-12-11
 */

public final class ColorBrewer {
  private static final Map<String,String[][]>
    SPECS = new HashMap<>();
  static {
    SPECS.put(
      "YlGn",
      new String[][] {
        new String[] { "#f7fcb9","#addd8e","#31a354"},
        new String[] { "#ffffcc","#c2e699","#78c679","#238443"},
        new String[] { "#ffffcc","#c2e699","#78c679","#31a354","#006837"},
        new String[] { "#ffffcc","#d9f0a3","#addd8e","#78c679","#31a354","#006837"},
        new String[] { "#ffffcc","#d9f0a3","#addd8e","#78c679","#41ab5d","#238443","#005a32"},
        new String[] { "#ffffe5","#f7fcb9","#d9f0a3","#addd8e","#78c679","#41ab5d","#238443","#005a32"},
        new String[] { "#ffffe5","#f7fcb9","#d9f0a3","#addd8e","#78c679","#41ab5d","#238443","#006837","#004529"},
        });
    SPECS.put(
      "YlGnBu",
      new String[][] {
        new String[] { "#edf8b1","#7fcdbb","#2c7fb8"},
        new String[] { "#ffffcc","#a1dab4","#41b6c4","#225ea8"},
        new String[] { "#ffffcc","#a1dab4","#41b6c4","#2c7fb8","#253494"},
        new String[] { "#ffffcc","#c7e9b4","#7fcdbb","#41b6c4","#2c7fb8","#253494"},
        new String[] { "#ffffcc","#c7e9b4","#7fcdbb","#41b6c4","#1d91c0","#225ea8","#0c2c84"},
        new String[] { "#ffffd9","#edf8b1","#c7e9b4","#7fcdbb","#41b6c4","#1d91c0","#225ea8","#0c2c84"},
        new String[] { "#ffffd9","#edf8b1","#c7e9b4","#7fcdbb","#41b6c4","#1d91c0","#225ea8","#253494","#081d58"},
        });
    SPECS.put(
      "GnBu",
      new String[][] {
        new String[] { "#e0f3db","#a8ddb5","#43a2ca"},
        new String[] { "#f0f9e8","#bae4bc","#7bccc4","#2b8cbe"},
        new String[] { "#f0f9e8","#bae4bc","#7bccc4","#43a2ca","#0868ac"},
        new String[] { "#f0f9e8","#ccebc5","#a8ddb5","#7bccc4","#43a2ca","#0868ac"},
        new String[] { "#f0f9e8","#ccebc5","#a8ddb5","#7bccc4","#4eb3d3","#2b8cbe","#08589e"},
        new String[] { "#f7fcf0","#e0f3db","#ccebc5","#a8ddb5","#7bccc4","#4eb3d3","#2b8cbe","#08589e"},
        new String[] { "#f7fcf0","#e0f3db","#ccebc5","#a8ddb5","#7bccc4","#4eb3d3","#2b8cbe","#0868ac","#084081"},
        });
    SPECS.put(
      "BuGn",
      new String[][] {
        new String[] { "#e5f5f9","#99d8c9","#2ca25f"},
        new String[] { "#edf8fb","#b2e2e2","#66c2a4","#238b45"},
        new String[] { "#edf8fb","#b2e2e2","#66c2a4","#2ca25f","#006d2c"},
        new String[] { "#edf8fb","#ccece6","#99d8c9","#66c2a4","#2ca25f","#006d2c"},
        new String[] { "#edf8fb","#ccece6","#99d8c9","#66c2a4","#41ae76","#238b45","#005824"},
        new String[] { "#f7fcfd","#e5f5f9","#ccece6","#99d8c9","#66c2a4","#41ae76","#238b45","#005824"},
        new String[] { "#f7fcfd","#e5f5f9","#ccece6","#99d8c9","#66c2a4","#41ae76","#238b45","#006d2c","#00441b"},
        });
    SPECS.put(
      "PuBuGn",
      new String[][] {
        new String[] { "#ece2f0","#a6bddb","#1c9099"},
        new String[] { "#f6eff7","#bdc9e1","#67a9cf","#02818a"},
        new String[] { "#f6eff7","#bdc9e1","#67a9cf","#1c9099","#016c59"},
        new String[] { "#f6eff7","#d0d1e6","#a6bddb","#67a9cf","#1c9099","#016c59"},
        new String[] { "#f6eff7","#d0d1e6","#a6bddb","#67a9cf","#3690c0","#02818a","#016450"},
        new String[] { "#fff7fb","#ece2f0","#d0d1e6","#a6bddb","#67a9cf","#3690c0","#02818a","#016450"},
        new String[] { "#fff7fb","#ece2f0","#d0d1e6","#a6bddb","#67a9cf","#3690c0","#02818a","#016c59","#014636"},
        });
    SPECS.put(
      "PuBu",
      new String[][] {
        new String[] { "#ece7f2","#a6bddb","#2b8cbe"},
        new String[] { "#f1eef6","#bdc9e1","#74a9cf","#0570b0"},
        new String[] { "#f1eef6","#bdc9e1","#74a9cf","#2b8cbe","#045a8d"},
        new String[] { "#f1eef6","#d0d1e6","#a6bddb","#74a9cf","#2b8cbe","#045a8d"},
        new String[] { "#f1eef6","#d0d1e6","#a6bddb","#74a9cf","#3690c0","#0570b0","#034e7b"},
        new String[] { "#fff7fb","#ece7f2","#d0d1e6","#a6bddb","#74a9cf","#3690c0","#0570b0","#034e7b"},
        new String[] { "#fff7fb","#ece7f2","#d0d1e6","#a6bddb","#74a9cf","#3690c0","#0570b0","#045a8d","#023858"},
        });
    SPECS.put(
      "BuPu",
      new String[][] {
        new String[] { "#e0ecf4","#9ebcda","#8856a7"},
        new String[] { "#edf8fb","#b3cde3","#8c96c6","#88419d"},
        new String[] { "#edf8fb","#b3cde3","#8c96c6","#8856a7","#810f7c"},
        new String[] { "#edf8fb","#bfd3e6","#9ebcda","#8c96c6","#8856a7","#810f7c"},
        new String[] { "#edf8fb","#bfd3e6","#9ebcda","#8c96c6","#8c6bb1","#88419d","#6e016b"},
        new String[] { "#f7fcfd","#e0ecf4","#bfd3e6","#9ebcda","#8c96c6","#8c6bb1","#88419d","#6e016b"},
        new String[] { "#f7fcfd","#e0ecf4","#bfd3e6","#9ebcda","#8c96c6","#8c6bb1","#88419d","#810f7c","#4d004b"},
        });
    SPECS.put(
      "RdPu",
      new String[][] {
        new String[] { "#fde0dd","#fa9fb5","#c51b8a"},
        new String[] { "#feebe2","#fbb4b9","#f768a1","#ae017e"},
        new String[] { "#feebe2","#fbb4b9","#f768a1","#c51b8a","#7a0177"},
        new String[] { "#feebe2","#fcc5c0","#fa9fb5","#f768a1","#c51b8a","#7a0177"},
        new String[] { "#feebe2","#fcc5c0","#fa9fb5","#f768a1","#dd3497","#ae017e","#7a0177"},
        new String[] { "#fff7f3","#fde0dd","#fcc5c0","#fa9fb5","#f768a1","#dd3497","#ae017e","#7a0177"},
        new String[] { "#fff7f3","#fde0dd","#fcc5c0","#fa9fb5","#f768a1","#dd3497","#ae017e","#7a0177","#49006a"},
        });
    SPECS.put(
      "PuRd",
      new String[][] {
        new String[] { "#e7e1ef","#c994c7","#dd1c77"},
        new String[] { "#f1eef6","#d7b5d8","#df65b0","#ce1256"},
        new String[] { "#f1eef6","#d7b5d8","#df65b0","#dd1c77","#980043"},
        new String[] { "#f1eef6","#d4b9da","#c994c7","#df65b0","#dd1c77","#980043"},
        new String[] { "#f1eef6","#d4b9da","#c994c7","#df65b0","#e7298a","#ce1256","#91003f"},
        new String[] { "#f7f4f9","#e7e1ef","#d4b9da","#c994c7","#df65b0","#e7298a","#ce1256","#91003f"},
        new String[] { "#f7f4f9","#e7e1ef","#d4b9da","#c994c7","#df65b0","#e7298a","#ce1256","#980043","#67001f"},
        });
    SPECS.put(
      "OrRd",
      new String[][] {
        new String[] { "#fee8c8","#fdbb84","#e34a33"},
        new String[] { "#fef0d9","#fdcc8a","#fc8d59","#d7301f"},
        new String[] { "#fef0d9","#fdcc8a","#fc8d59","#e34a33","#b30000"},
        new String[] { "#fef0d9","#fdd49e","#fdbb84","#fc8d59","#e34a33","#b30000"},
        new String[] { "#fef0d9","#fdd49e","#fdbb84","#fc8d59","#ef6548","#d7301f","#990000"},
        new String[] { "#fff7ec","#fee8c8","#fdd49e","#fdbb84","#fc8d59","#ef6548","#d7301f","#990000"},
        new String[] { "#fff7ec","#fee8c8","#fdd49e","#fdbb84","#fc8d59","#ef6548","#d7301f","#b30000","#7f0000"},
        });
    SPECS.put(
      "YlOrRd",
      new String[][] {
        new String[] { "#ffeda0","#feb24c","#f03b20"},
        new String[] { "#ffffb2","#fecc5c","#fd8d3c","#e31a1c"},
        new String[] { "#ffffb2","#fecc5c","#fd8d3c","#f03b20","#bd0026"},
        new String[] { "#ffffb2","#fed976","#feb24c","#fd8d3c","#f03b20","#bd0026"},
        new String[] { "#ffffb2","#fed976","#feb24c","#fd8d3c","#fc4e2a","#e31a1c","#b10026"},
        new String[] { "#ffffcc","#ffeda0","#fed976","#feb24c","#fd8d3c","#fc4e2a","#e31a1c","#b10026"},
        new String[] { "#ffffcc","#ffeda0","#fed976","#feb24c","#fd8d3c","#fc4e2a","#e31a1c","#bd0026","#800026"},
        });
    SPECS.put(
      "YlOrBr",
      new String[][] {
        new String[] { "#fff7bc","#fec44f","#d95f0e"},
        new String[] { "#ffffd4","#fed98e","#fe9929","#cc4c02"},
        new String[] { "#ffffd4","#fed98e","#fe9929","#d95f0e","#993404"},
        new String[] { "#ffffd4","#fee391","#fec44f","#fe9929","#d95f0e","#993404"},
        new String[] { "#ffffd4","#fee391","#fec44f","#fe9929","#ec7014","#cc4c02","#8c2d04"},
        new String[] { "#ffffe5","#fff7bc","#fee391","#fec44f","#fe9929","#ec7014","#cc4c02","#8c2d04"},
        new String[] { "#ffffe5","#fff7bc","#fee391","#fec44f","#fe9929","#ec7014","#cc4c02","#993404","#662506"},
        });
    SPECS.put(
      "Purples",
      new String[][] {
        new String[] { "#efedf5","#bcbddc","#756bb1"},
        new String[] { "#f2f0f7","#cbc9e2","#9e9ac8","#6a51a3"},
        new String[] { "#f2f0f7","#cbc9e2","#9e9ac8","#756bb1","#54278f"},
        new String[] { "#f2f0f7","#dadaeb","#bcbddc","#9e9ac8","#756bb1","#54278f"},
        new String[] { "#f2f0f7","#dadaeb","#bcbddc","#9e9ac8","#807dba","#6a51a3","#4a1486"},
        new String[] { "#fcfbfd","#efedf5","#dadaeb","#bcbddc","#9e9ac8","#807dba","#6a51a3","#4a1486"},
        new String[] { "#fcfbfd","#efedf5","#dadaeb","#bcbddc","#9e9ac8","#807dba","#6a51a3","#54278f","#3f007d"},
        });
    SPECS.put(
      "Blues",
      new String[][] {
        new String[] { "#deebf7","#9ecae1","#3182bd"},
        new String[] { "#eff3ff","#bdd7e7","#6baed6","#2171b5"},
        new String[] { "#eff3ff","#bdd7e7","#6baed6","#3182bd","#08519c"},
        new String[] { "#eff3ff","#c6dbef","#9ecae1","#6baed6","#3182bd","#08519c"},
        new String[] { "#eff3ff","#c6dbef","#9ecae1","#6baed6","#4292c6","#2171b5","#084594"},
        new String[] { "#f7fbff","#deebf7","#c6dbef","#9ecae1","#6baed6","#4292c6","#2171b5","#084594"},
        new String[] { "#f7fbff","#deebf7","#c6dbef","#9ecae1","#6baed6","#4292c6","#2171b5","#08519c","#08306b"},
        });
    SPECS.put(
      "Greens",
      new String[][] {
        new String[] { "#e5f5e0","#a1d99b","#31a354"},
        new String[] { "#edf8e9","#bae4b3","#74c476","#238b45"},
        new String[] { "#edf8e9","#bae4b3","#74c476","#31a354","#006d2c"},
        new String[] { "#edf8e9","#c7e9c0","#a1d99b","#74c476","#31a354","#006d2c"},
        new String[] { "#edf8e9","#c7e9c0","#a1d99b","#74c476","#41ab5d","#238b45","#005a32"},
        new String[] { "#f7fcf5","#e5f5e0","#c7e9c0","#a1d99b","#74c476","#41ab5d","#238b45","#005a32"},
        new String[] { "#f7fcf5","#e5f5e0","#c7e9c0","#a1d99b","#74c476","#41ab5d","#238b45","#006d2c","#00441b"},
        });
    SPECS.put(
      "Oranges",
      new String[][] {
        new String[] { "#fee6ce","#fdae6b","#e6550d"},
        new String[] { "#feedde","#fdbe85","#fd8d3c","#d94701"},
        new String[] { "#feedde","#fdbe85","#fd8d3c","#e6550d","#a63603"},
        new String[] { "#feedde","#fdd0a2","#fdae6b","#fd8d3c","#e6550d","#a63603"},
        new String[] { "#feedde","#fdd0a2","#fdae6b","#fd8d3c","#f16913","#d94801","#8c2d04"},
        new String[] { "#fff5eb","#fee6ce","#fdd0a2","#fdae6b","#fd8d3c","#f16913","#d94801","#8c2d04"},
        new String[] { "#fff5eb","#fee6ce","#fdd0a2","#fdae6b","#fd8d3c","#f16913","#d94801","#a63603","#7f2704"},
        });
    SPECS.put(
      "Reds",
      new String[][] {
        new String[] { "#fee0d2","#fc9272","#de2d26"},
        new String[] { "#fee5d9","#fcae91","#fb6a4a","#cb181d"},
        new String[] { "#fee5d9","#fcae91","#fb6a4a","#de2d26","#a50f15"},
        new String[] { "#fee5d9","#fcbba1","#fc9272","#fb6a4a","#de2d26","#a50f15"},
        new String[] { "#fee5d9","#fcbba1","#fc9272","#fb6a4a","#ef3b2c","#cb181d","#99000d"},
        new String[] { "#fff5f0","#fee0d2","#fcbba1","#fc9272","#fb6a4a","#ef3b2c","#cb181d","#99000d"},
        new String[] { "#fff5f0","#fee0d2","#fcbba1","#fc9272","#fb6a4a","#ef3b2c","#cb181d","#a50f15","#67000d"},
        });
    SPECS.put(
      "Greys",
      new String[][] {
        new String[] { "#f0f0f0","#bdbdbd","#636363"},
        new String[] { "#f7f7f7","#cccccc","#969696","#525252"},
        new String[] { "#f7f7f7","#cccccc","#969696","#636363","#252525"},
        new String[] { "#f7f7f7","#d9d9d9","#bdbdbd","#969696","#636363","#252525"},
        new String[] { "#f7f7f7","#d9d9d9","#bdbdbd","#969696","#737373","#525252","#252525"},
        new String[] { "#ffffff","#f0f0f0","#d9d9d9","#bdbdbd","#969696","#737373","#525252","#252525"},
        new String[] { "#ffffff","#f0f0f0","#d9d9d9","#bdbdbd","#969696","#737373","#525252","#252525","#000000"},
        });
    SPECS.put(
      "PuOr",
      new String[][] {
        new String[] { "#f1a340","#f7f7f7","#998ec3"},
        new String[] { "#e66101","#fdb863","#b2abd2","#5e3c99"},
        new String[] { "#e66101","#fdb863","#f7f7f7","#b2abd2","#5e3c99"},
        new String[] { "#b35806","#f1a340","#fee0b6","#d8daeb","#998ec3","#542788"},
        new String[] { "#b35806","#f1a340","#fee0b6","#f7f7f7","#d8daeb","#998ec3","#542788"},
        new String[] { "#b35806","#e08214","#fdb863","#fee0b6","#d8daeb","#b2abd2","#8073ac","#542788"},
        new String[] { "#b35806","#e08214","#fdb863","#fee0b6","#f7f7f7","#d8daeb","#b2abd2","#8073ac","#542788"},
        new String[] { "#7f3b08","#b35806","#e08214","#fdb863","#fee0b6","#d8daeb","#b2abd2","#8073ac","#542788","#2d004b"},
        new String[] { "#7f3b08","#b35806","#e08214","#fdb863","#fee0b6","#f7f7f7","#d8daeb","#b2abd2","#8073ac","#542788","#2d004b"},
        });
    SPECS.put(
      "BrBG",
      new String[][] {
        new String[] { "#d8b365","#f5f5f5","#5ab4ac"},
        new String[] { "#a6611a","#dfc27d","#80cdc1","#018571"},
        new String[] { "#a6611a","#dfc27d","#f5f5f5","#80cdc1","#018571"},
        new String[] { "#8c510a","#d8b365","#f6e8c3","#c7eae5","#5ab4ac","#01665e"},
        new String[] { "#8c510a","#d8b365","#f6e8c3","#f5f5f5","#c7eae5","#5ab4ac","#01665e"},
        new String[] { "#8c510a","#bf812d","#dfc27d","#f6e8c3","#c7eae5","#80cdc1","#35978f","#01665e"},
        new String[] { "#8c510a","#bf812d","#dfc27d","#f6e8c3","#f5f5f5","#c7eae5","#80cdc1","#35978f","#01665e"},
        new String[] { "#543005","#8c510a","#bf812d","#dfc27d","#f6e8c3","#c7eae5","#80cdc1","#35978f","#01665e","#003c30"},
        new String[] { "#543005","#8c510a","#bf812d","#dfc27d","#f6e8c3","#f5f5f5","#c7eae5","#80cdc1","#35978f","#01665e","#003c30"},
        });
    SPECS.put(
      "PRGn",
      new String[][] {
        new String[] { "#af8dc3","#f7f7f7","#7fbf7b"},
        new String[] { "#7b3294","#c2a5cf","#a6dba0","#008837"},
        new String[] { "#7b3294","#c2a5cf","#f7f7f7","#a6dba0","#008837"},
        new String[] { "#762a83","#af8dc3","#e7d4e8","#d9f0d3","#7fbf7b","#1b7837"},
        new String[] { "#762a83","#af8dc3","#e7d4e8","#f7f7f7","#d9f0d3","#7fbf7b","#1b7837"},
        new String[] { "#762a83","#9970ab","#c2a5cf","#e7d4e8","#d9f0d3","#a6dba0","#5aae61","#1b7837"},
        new String[] { "#762a83","#9970ab","#c2a5cf","#e7d4e8","#f7f7f7","#d9f0d3","#a6dba0","#5aae61","#1b7837"},
        new String[] { "#40004b","#762a83","#9970ab","#c2a5cf","#e7d4e8","#d9f0d3","#a6dba0","#5aae61","#1b7837","#00441b"},
        new String[] { "#40004b","#762a83","#9970ab","#c2a5cf","#e7d4e8","#f7f7f7","#d9f0d3","#a6dba0","#5aae61","#1b7837","#00441b"},
        });
    SPECS.put(
      "PiYG",
      new String[][] {
        new String[] { "#e9a3c9","#f7f7f7","#a1d76a"},
        new String[] { "#d01c8b","#f1b6da","#b8e186","#4dac26"},
        new String[] { "#d01c8b","#f1b6da","#f7f7f7","#b8e186","#4dac26"},
        new String[] { "#c51b7d","#e9a3c9","#fde0ef","#e6f5d0","#a1d76a","#4d9221"},
        new String[] { "#c51b7d","#e9a3c9","#fde0ef","#f7f7f7","#e6f5d0","#a1d76a","#4d9221"},
        new String[] { "#c51b7d","#de77ae","#f1b6da","#fde0ef","#e6f5d0","#b8e186","#7fbc41","#4d9221"},
        new String[] { "#c51b7d","#de77ae","#f1b6da","#fde0ef","#f7f7f7","#e6f5d0","#b8e186","#7fbc41","#4d9221"},
        new String[] { "#8e0152","#c51b7d","#de77ae","#f1b6da","#fde0ef","#e6f5d0","#b8e186","#7fbc41","#4d9221","#276419"},
        new String[] { "#8e0152","#c51b7d","#de77ae","#f1b6da","#fde0ef","#f7f7f7","#e6f5d0","#b8e186","#7fbc41","#4d9221","#276419"},
        });
    SPECS.put(
      "RdBu",
      new String[][] {
        new String[] { "#ef8a62","#f7f7f7","#67a9cf"},
        new String[] { "#ca0020","#f4a582","#92c5de","#0571b0"},
        new String[] { "#ca0020","#f4a582","#f7f7f7","#92c5de","#0571b0"},
        new String[] { "#b2182b","#ef8a62","#fddbc7","#d1e5f0","#67a9cf","#2166ac"},
        new String[] { "#b2182b","#ef8a62","#fddbc7","#f7f7f7","#d1e5f0","#67a9cf","#2166ac"},
        new String[] { "#b2182b","#d6604d","#f4a582","#fddbc7","#d1e5f0","#92c5de","#4393c3","#2166ac"},
        new String[] { "#b2182b","#d6604d","#f4a582","#fddbc7","#f7f7f7","#d1e5f0","#92c5de","#4393c3","#2166ac"},
        new String[] { "#67001f","#b2182b","#d6604d","#f4a582","#fddbc7","#d1e5f0","#92c5de","#4393c3","#2166ac","#053061"},
        new String[] { "#67001f","#b2182b","#d6604d","#f4a582","#fddbc7","#f7f7f7","#d1e5f0","#92c5de","#4393c3","#2166ac","#053061"},
        });
    SPECS.put(
      "RdGy",
      new String[][] {
        new String[] { "#ef8a62","#ffffff","#999999"},
        new String[] { "#ca0020","#f4a582","#bababa","#404040"},
        new String[] { "#ca0020","#f4a582","#ffffff","#bababa","#404040"},
        new String[] { "#b2182b","#ef8a62","#fddbc7","#e0e0e0","#999999","#4d4d4d"},
        new String[] { "#b2182b","#ef8a62","#fddbc7","#ffffff","#e0e0e0","#999999","#4d4d4d"},
        new String[] { "#b2182b","#d6604d","#f4a582","#fddbc7","#e0e0e0","#bababa","#878787","#4d4d4d"},
        new String[] { "#b2182b","#d6604d","#f4a582","#fddbc7","#ffffff","#e0e0e0","#bababa","#878787","#4d4d4d"},
        new String[] { "#67001f","#b2182b","#d6604d","#f4a582","#fddbc7","#e0e0e0","#bababa","#878787","#4d4d4d","#1a1a1a"},
        new String[] { "#67001f","#b2182b","#d6604d","#f4a582","#fddbc7","#ffffff","#e0e0e0","#bababa","#878787","#4d4d4d","#1a1a1a"},
        });
    SPECS.put(
      "RdYlBu",
      new String[][] {
        new String[] { "#fc8d59","#ffffbf","#91bfdb"},
        new String[] { "#d7191c","#fdae61","#abd9e9","#2c7bb6"},
        new String[] { "#d7191c","#fdae61","#ffffbf","#abd9e9","#2c7bb6"},
        new String[] { "#d73027","#fc8d59","#fee090","#e0f3f8","#91bfdb","#4575b4"},
        new String[] { "#d73027","#fc8d59","#fee090","#ffffbf","#e0f3f8","#91bfdb","#4575b4"},
        new String[] { "#d73027","#f46d43","#fdae61","#fee090","#e0f3f8","#abd9e9","#74add1","#4575b4"},
        new String[] { "#d73027","#f46d43","#fdae61","#fee090","#ffffbf","#e0f3f8","#abd9e9","#74add1","#4575b4"},
        new String[] { "#a50026","#d73027","#f46d43","#fdae61","#fee090","#e0f3f8","#abd9e9","#74add1","#4575b4","#313695"},
        new String[] { "#a50026","#d73027","#f46d43","#fdae61","#fee090","#ffffbf","#e0f3f8","#abd9e9","#74add1","#4575b4","#313695"},
        });
    SPECS.put(
      "Spectral",
      new String[][] {
        new String[] { "#fc8d59","#ffffbf","#99d594"},
        new String[] { "#d7191c","#fdae61","#abdda4","#2b83ba"},
        new String[] { "#d7191c","#fdae61","#ffffbf","#abdda4","#2b83ba"},
        new String[] { "#d53e4f","#fc8d59","#fee08b","#e6f598","#99d594","#3288bd"},
        new String[] { "#d53e4f","#fc8d59","#fee08b","#ffffbf","#e6f598","#99d594","#3288bd"},
        new String[] { "#d53e4f","#f46d43","#fdae61","#fee08b","#e6f598","#abdda4","#66c2a5","#3288bd"},
        new String[] { "#d53e4f","#f46d43","#fdae61","#fee08b","#ffffbf","#e6f598","#abdda4","#66c2a5","#3288bd"},
        new String[] { "#9e0142","#d53e4f","#f46d43","#fdae61","#fee08b","#e6f598","#abdda4","#66c2a5","#3288bd","#5e4fa2"},
        new String[] { "#9e0142","#d53e4f","#f46d43","#fdae61","#fee08b","#ffffbf","#e6f598","#abdda4","#66c2a5","#3288bd","#5e4fa2"},
        });
    SPECS.put(
      "RdYlGn",
      new String[][] {
        new String[] { "#fc8d59","#ffffbf","#91cf60"},
        new String[] { "#d7191c","#fdae61","#a6d96a","#1a9641"},
        new String[] { "#d7191c","#fdae61","#ffffbf","#a6d96a","#1a9641"},
        new String[] { "#d73027","#fc8d59","#fee08b","#d9ef8b","#91cf60","#1a9850"},
        new String[] { "#d73027","#fc8d59","#fee08b","#ffffbf","#d9ef8b","#91cf60","#1a9850"},
        new String[] { "#d73027","#f46d43","#fdae61","#fee08b","#d9ef8b","#a6d96a","#66bd63","#1a9850"},
        new String[] { "#d73027","#f46d43","#fdae61","#fee08b","#ffffbf","#d9ef8b","#a6d96a","#66bd63","#1a9850"},
        new String[] { "#a50026","#d73027","#f46d43","#fdae61","#fee08b","#d9ef8b","#a6d96a","#66bd63","#1a9850","#006837"},
        new String[] { "#a50026","#d73027","#f46d43","#fdae61","#fee08b","#ffffbf","#d9ef8b","#a6d96a","#66bd63","#1a9850","#006837"},
        });
    SPECS.put(
      "Accent",
      new String[][] {
        new String[] { "#7fc97f","#beaed4","#fdc086"},
        new String[] { "#7fc97f","#beaed4","#fdc086","#ffff99"},
        new String[] { "#7fc97f","#beaed4","#fdc086","#ffff99","#386cb0"},
        new String[] { "#7fc97f","#beaed4","#fdc086","#ffff99","#386cb0","#f0027f"},
        new String[] { "#7fc97f","#beaed4","#fdc086","#ffff99","#386cb0","#f0027f","#bf5b17"},
        new String[] { "#7fc97f","#beaed4","#fdc086","#ffff99","#386cb0","#f0027f","#bf5b17","#666666"},
        });
    SPECS.put(
      "Dark2",
      new String[][] {
        new String[] { "#1b9e77","#d95f02","#7570b3"},
        new String[] { "#1b9e77","#d95f02","#7570b3","#e7298a"},
        new String[] { "#1b9e77","#d95f02","#7570b3","#e7298a","#66a61e"},
        new String[] { "#1b9e77","#d95f02","#7570b3","#e7298a","#66a61e","#e6ab02"},
        new String[] { "#1b9e77","#d95f02","#7570b3","#e7298a","#66a61e","#e6ab02","#a6761d"},
        new String[] { "#1b9e77","#d95f02","#7570b3","#e7298a","#66a61e","#e6ab02","#a6761d","#666666"},
        });
    SPECS.put(
      "Paired",
      new String[][] {
        new String[] { "#a6cee3","#1f78b4","#b2df8a"},
        new String[] { "#a6cee3","#1f78b4","#b2df8a","#33a02c"},
        new String[] { "#a6cee3","#1f78b4","#b2df8a","#33a02c","#fb9a99"},
        new String[] { "#a6cee3","#1f78b4","#b2df8a","#33a02c","#fb9a99","#e31a1c"},
        new String[] { "#a6cee3","#1f78b4","#b2df8a","#33a02c","#fb9a99","#e31a1c","#fdbf6f"},
        new String[] { "#a6cee3","#1f78b4","#b2df8a","#33a02c","#fb9a99","#e31a1c","#fdbf6f","#ff7f00"},
        new String[] { "#a6cee3","#1f78b4","#b2df8a","#33a02c","#fb9a99","#e31a1c","#fdbf6f","#ff7f00","#cab2d6"},
        new String[] { "#a6cee3","#1f78b4","#b2df8a","#33a02c","#fb9a99","#e31a1c","#fdbf6f","#ff7f00","#cab2d6","#6a3d9a"},
        new String[] { "#a6cee3","#1f78b4","#b2df8a","#33a02c","#fb9a99","#e31a1c","#fdbf6f","#ff7f00","#cab2d6","#6a3d9a","#ffff99"},
        new String[] { "#a6cee3","#1f78b4","#b2df8a","#33a02c","#fb9a99","#e31a1c","#fdbf6f","#ff7f00","#cab2d6","#6a3d9a","#ffff99","#b15928"},
        });
    SPECS.put(
      "Pastel1",
      new String[][] {
        new String[] { "#fbb4ae","#b3cde3","#ccebc5"},
        new String[] { "#fbb4ae","#b3cde3","#ccebc5","#decbe4"},
        new String[] { "#fbb4ae","#b3cde3","#ccebc5","#decbe4","#fed9a6"},
        new String[] { "#fbb4ae","#b3cde3","#ccebc5","#decbe4","#fed9a6","#ffffcc"},
        new String[] { "#fbb4ae","#b3cde3","#ccebc5","#decbe4","#fed9a6","#ffffcc","#e5d8bd"},
        new String[] { "#fbb4ae","#b3cde3","#ccebc5","#decbe4","#fed9a6","#ffffcc","#e5d8bd","#fddaec"},
        new String[] { "#fbb4ae","#b3cde3","#ccebc5","#decbe4","#fed9a6","#ffffcc","#e5d8bd","#fddaec","#f2f2f2"},
        });
    SPECS.put(
      "Pastel2",
      new String[][] {
        new String[] { "#b3e2cd","#fdcdac","#cbd5e8"},
        new String[] { "#b3e2cd","#fdcdac","#cbd5e8","#f4cae4"},
        new String[] { "#b3e2cd","#fdcdac","#cbd5e8","#f4cae4","#e6f5c9"},
        new String[] { "#b3e2cd","#fdcdac","#cbd5e8","#f4cae4","#e6f5c9","#fff2ae"},
        new String[] { "#b3e2cd","#fdcdac","#cbd5e8","#f4cae4","#e6f5c9","#fff2ae","#f1e2cc"},
        new String[] { "#b3e2cd","#fdcdac","#cbd5e8","#f4cae4","#e6f5c9","#fff2ae","#f1e2cc","#cccccc"},
        });
    SPECS.put(
      "Set1",
      new String[][] {
        new String[] { "#e41a1c","#377eb8","#4daf4a"},
        new String[] { "#e41a1c","#377eb8","#4daf4a","#984ea3"},
        new String[] { "#e41a1c","#377eb8","#4daf4a","#984ea3","#ff7f00"},
        new String[] { "#e41a1c","#377eb8","#4daf4a","#984ea3","#ff7f00","#ffff33"},
        new String[] { "#e41a1c","#377eb8","#4daf4a","#984ea3","#ff7f00","#ffff33","#a65628"},
        new String[] { "#e41a1c","#377eb8","#4daf4a","#984ea3","#ff7f00","#ffff33","#a65628","#f781bf"},
        new String[] { "#e41a1c","#377eb8","#4daf4a","#984ea3","#ff7f00","#ffff33","#a65628","#f781bf","#999999"},
        });
    SPECS.put(
      "Set2",
      new String[][] {
        new String[] { "#66c2a5","#fc8d62","#8da0cb"},
        new String[] { "#66c2a5","#fc8d62","#8da0cb","#e78ac3"},
        new String[] { "#66c2a5","#fc8d62","#8da0cb","#e78ac3","#a6d854"},
        new String[] { "#66c2a5","#fc8d62","#8da0cb","#e78ac3","#a6d854","#ffd92f"},
        new String[] { "#66c2a5","#fc8d62","#8da0cb","#e78ac3","#a6d854","#ffd92f","#e5c494"},
        new String[] { "#66c2a5","#fc8d62","#8da0cb","#e78ac3","#a6d854","#ffd92f","#e5c494","#b3b3b3"},
        });
    SPECS.put(
      "Set3",
      new String[][] {
        new String[] { "#8dd3c7","#ffffb3","#bebada"},
        new String[] { "#8dd3c7","#ffffb3","#bebada","#fb8072"},
        new String[] { "#8dd3c7","#ffffb3","#bebada","#fb8072","#80b1d3"},
        new String[] { "#8dd3c7","#ffffb3","#bebada","#fb8072","#80b1d3","#fdb462"},
        new String[] { "#8dd3c7","#ffffb3","#bebada","#fb8072","#80b1d3","#fdb462","#b3de69"},
        new String[] { "#8dd3c7","#ffffb3","#bebada","#fb8072","#80b1d3","#fdb462","#b3de69","#fccde5"},
        new String[] { "#8dd3c7","#ffffb3","#bebada","#fb8072","#80b1d3","#fdb462","#b3de69","#fccde5","#d9d9d9"},
        new String[] { "#8dd3c7","#ffffb3","#bebada","#fb8072","#80b1d3","#fdb462","#b3de69","#fccde5","#d9d9d9","#bc80bd"},
        new String[] { "#8dd3c7","#ffffb3","#bebada","#fb8072","#80b1d3","#fdb462","#b3de69","#fccde5","#d9d9d9","#bc80bd","#ccebc5"},
        new String[] { "#8dd3c7","#ffffb3","#bebada","#fb8072","#80b1d3","#fdb462","#b3de69","#fccde5","#d9d9d9","#bc80bd","#ccebc5","#ffed6f"},
        });
  }

  public static final String[] specs (final String name,
                                      final int size) {
    final String[][] arrays = SPECS.get(name);
    assert null != arrays : "No ColorBrewer scheme named: " + name;
    for (final String[] specs : arrays) {
      if (specs.length == size) { return specs; } }
    throw new UnsupportedOperationException(
      "No ColorBrewer scheme named: " + name + " of size: " + size); }
  //--------------------------------------------------------------------
} // end class
//--------------------------------------------------------------------
