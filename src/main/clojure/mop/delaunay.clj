(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;------------------------------------------------------------------------------
(ns mop.delaunay
  {:doc     "Utils related to delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-08"}

  (:require
   [mop.commons.time :as mct])
  (:import
   [java.util Collection Map]
   [javafx.scene Group]
   [mop.java.geom.mesh TriangleMesh]
   [mop.java.geometry.delaunay DelaunayBuilder Util]
   [mop.java.geometry.delaunay.cdsbw CDSBWDelaunayBuilder]
   [mop.java.geometry.delaunay.gg4 GG4SubdivisionBuilder]
   [mop.java.geometry.delaunay.hedge HLischinskiIncrementalBuilder]
   [mop.java.geometry.delaunay.jts JTSDelaunayBuilder]
   [mop.java.geometry.delaunay.qedge QLischinskiIncrementalBuilder]
   [mop.java.jfx JFX]
   [org.apache.commons.lang3 StringUtils]))
;;------------------------------------------------------------------------------
(defn make-triangle ^TriangleMesh [^Iterable points]
  (Util/triangleFrame points))
(defn make-rectangle ^TriangleMesh [^Iterable points]
  (Util/rectangleFrame points))
(defn make-hexagon ^TriangleMesh [^Iterable points]
  (Util/hexagonFrame points))
(def frame-makers [make-triangle make-rectangle make-hexagon])
;;------------------------------------------------------------------------------
(defn make-jts ^DelaunayBuilder [^TriangleMesh frame]
  (JTSDelaunayBuilder/make frame))
(defn make-hedge ^DelaunayBuilder [^TriangleMesh frame]
  (HLischinskiIncrementalBuilder/make frame))
(defn make-qedge ^DelaunayBuilder [^TriangleMesh frame]
  (QLischinskiIncrementalBuilder/make frame))
(defn make-gg4 ^DelaunayBuilder [^TriangleMesh frame]
  (GG4SubdivisionBuilder/make frame))
(defn make-cdsbw ^DelaunayBuilder [^TriangleMesh frame]
  (CDSBWDelaunayBuilder/eagerD2 frame))
(defn make-robust-cdsbw ^DelaunayBuilder [^TriangleMesh frame]
  (CDSBWDelaunayBuilder/robust frame))

(def builder-makers
  [make-jts
   make-hedge make-qedge make-gg4
   make-cdsbw
   make-robust-cdsbw])
;;------------------------------------------------------------------------------
(defn jfx-edges ^Group [^DelaunayBuilder builder
                        ^Map sites
                        ^Collection exclude]
  (.prepareSites builder sites)
  (mct/seconds
    (str (StringUtils/rightPad (.name builder) 36) " " (count sites) " ")
    (.insertPreparedSites builder))
  (let [edgeCoords (Util/edgeCoordinates (.emitMesh builder) exclude)]
    (JFX/edges edgeCoords (.color builder) (.name builder))))

