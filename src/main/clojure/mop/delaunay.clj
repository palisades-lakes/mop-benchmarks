(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;------------------------------------------------------------------------------
(ns mop.delaunay
  {:doc     "Utils related to delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-03"}

  (:import
   [java.util Collection Map]
   [javafx.scene Group]
   [mop.java.geom.mesh TriangleMesh]
   [mop.java.geometry.delaunay DelaunayBuilder Util]
   [mop.java.geometry.delaunay.cdsbw
    CDSBWDelaunayBuilder RobustCDSBWDelaunayBuilder]
   [mop.java.geometry.delaunay.gg4 GG4SubdivisionBuilder]
   [mop.java.geometry.delaunay.hedge HLischinskiIncrementalBuilder]
   [mop.java.geometry.delaunay.jts JTSDelaunayBuilder]
   [mop.java.geometry.delaunay.qedge QLischinskiIncrementalBuilder]
   [mop.java.geometry.euclidean VectorD2]
   [mop.java.jfx JFX]))
;;------------------------------------------------------------------------------
;; TODO: bounding polygons for sites --- first fix java code
(defn make-triangle ^TriangleMesh []
  (let [p0 (VectorD2. -1.0 -1.0)
        p1 (VectorD2.  2.0 -1.0)
        p2 (VectorD2.  0.5  3.0)]
    (Util/triangleFrame p0 p1 p2)))
(defn make-rectangle ^TriangleMesh []
  (Util/rectangleFrame 0.0 1.0 0.0 1.0))
(defn make-hexagon ^TriangleMesh []
  (Util/hexagonFrame 0.0 1.0 0.0 1.0))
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
  (CDSBWDelaunayBuilder/make frame))
(defn make-robust-cdsbw ^DelaunayBuilder [^TriangleMesh frame]
  (RobustCDSBWDelaunayBuilder/make frame))

(def builder-makers
  [make-jts make-hedge make-qedge make-gg4 make-cdsbw make-robust-cdsbw])
;;------------------------------------------------------------------------------
(defn jfx-edges ^Group [^DelaunayBuilder builder
                        ^Map sites
                        ^Collection exclude]
  (.prepareSites builder sites)
  (.insertPreparedSites builder)
  (let [edgeCoords (Util/edgeCoordinates (.emitMesh builder) exclude)]
    (JFX/edges edgeCoords (.color builder) (.name builder))))



