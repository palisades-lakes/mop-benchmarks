(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;------------------------------------------------------------------------------
(ns mop.delaunay
  {:doc     "Utils related to delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-10"}

  (:require
   [clojure.java.io :as io]
   [mop.commons.time :as mct])
  (:import
   [java.io File]
   [java.time LocalDateTime]
   [java.time.format DateTimeFormatter]
   [java.util Collection Map Set]
   [javafx.scene Group]
   [mop.java.geom.mesh TriangleMesh]
   [mop.java.geometry.delaunay DelaunayBuilder Util]
   [mop.java.geometry.delaunay.cdsbw CDSBWDelaunayBuilder FaceDelaunayBuilder PredDelaunayBuilder]
   [mop.java.geometry.delaunay.gg4 GG4SubdivisionBuilder]
   [mop.java.geometry.delaunay.hedge HLischinskiIncrementalBuilder]
   [mop.java.geometry.delaunay.jts JTSDelaunayBuilder]
   [mop.java.geometry.delaunay.qedge QLischinskiIncrementalBuilder]
   [mop.java.jfx JFX]))
;;------------------------------------------------------------------------------
;; TODO: should be elsewhere
(def ^:private ^DateTimeFormatter DTF
  (DateTimeFormatter/ofPattern "yyyyMMdd-HHmmss"))
(defn ^String now [] (.format (LocalDateTime/now) DTF))
(defn ^File output-file [^String folder ^String filename]
  (let [^File f (File. folder (str filename "-" (now) ".txt"))]
    (io/make-parents f)
    f))
;;------------------------------------------------------------------------------
(defn make-triangle ^TriangleMesh [^Iterable points]
  (Util/triangleFrame points))
(defn make-rectangle ^TriangleMesh [^Iterable points]
  (Util/rectangleFrame points))
(defn make-hexagon ^TriangleMesh [^Iterable points]
  (Util/hexagonFrame points))
#_(def frame-makers [make-triangle make-rectangle make-hexagon])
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
(defn make-eager ^DelaunayBuilder [^TriangleMesh frame]
  (PredDelaunayBuilder/eagerD2 frame))
(defn make-robust ^DelaunayBuilder [^TriangleMesh frame]
  (PredDelaunayBuilder/robust frame))
(defn face-eager ^DelaunayBuilder [^TriangleMesh frame]
  (FaceDelaunayBuilder/eagerD2 frame))
(defn face-robust ^DelaunayBuilder [^TriangleMesh frame]
  (FaceDelaunayBuilder/robust frame))

;;------------------------------------------------------------------------------

(defn ^String builder-count-string [^DelaunayBuilder builder n]
  (String/format "%-36s %7d" (to-array [(.name builder) n])))

;;------------------------------------------------------------------------------

(defn triangulate ^TriangleMesh [^DelaunayBuilder builder
                                 ^Map sites
                                 ^Set exclude]
  (assert (<= 3 (count sites))) ;; otherwise pruning will remove all faces
  (.prepareSites builder sites)
  ;(System/gc)
  ;(System/gc)
  (mct/seconds
    (builder-count-string builder (count sites))
    (.insertPreparedSites builder))
  (let [mesh (Util/prune (.emitMesh builder) exclude)]
    (println (builder-count-string builder (count (.faces (.cmplx mesh)))))
    mesh))

;;------------------------------------------------------------------------------

(defn jfx-edges ^Group [^DelaunayBuilder builder
                        ^TriangleMesh mesh
                        ^Collection exclude]
  (JFX/edges
    (Util/edgeCoordinates mesh exclude)
    (.color builder)
    (.name builder)))

