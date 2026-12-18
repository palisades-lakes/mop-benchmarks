(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;------------------------------------------------------------------------------
(ns mop.delaunay
  {:doc     "Utils related to delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-16"}

  (:require
   [clojure.java.io :as io]
   [mop.commons.time :as mct])
  (:import
   [java.io File]
   [java.time LocalDateTime]
   [java.time.format DateTimeFormatter]
   [java.util Collection List Map Set]
   [java.util.function BiFunction Supplier]
   [javafx.scene Group]
   [mop.java.geom.mesh TriangleMesh]
   [mop.java.geometry.delaunay DelaunayBuilder Site Util]
   [mop.java.geometry.delaunay.cdsbw CDSBWDelaunayBuilder]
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
(def edge-builders [make-jts make-hedge make-qedge make-gg4])

(defn cdsbw-builders [locator-builders]
  (flatten
    (mapv
    (fn [^BiFunction p]
      (mapv
        (fn [^Supplier l]
          (fn [frame]
            (let [b (CDSBWDelaunayBuilder/make p l)]
              (.initialize b frame)
              b)))
        locator-builders))
    CDSBWDelaunayBuilder/PREDICATE_BUILDERS)))

(def builder-makers
  (concat
    (cdsbw-builders CDSBWDelaunayBuilder/LOCATOR_BUILDERS)
    edge-builders))

;;------------------------------------------------------------------------------

(defn ^String builder-count-string [^DelaunayBuilder builder n]
  (String/format "%-50s %7d" (to-array [(.name builder) n])))

;;------------------------------------------------------------------------------

(defn triangulate ^TriangleMesh [^DelaunayBuilder builder
                                 ^Map sites
                                 ^Set exclude]
  (assert (<= 3 (count sites))) ;; otherwise pruning will remove all faces
  (.prepareSites builder sites)
  (mct/seconds
    (builder-count-string builder (count sites))
    (.insertPreparedSites builder))
  (let [mesh (Util/prune (.emitMesh builder) exclude)]
    (println (builder-count-string builder (count (.faces (.cmplx mesh)))))
    (flush)
    mesh))

;;------------------------------------------------------------------------------

(defn jfx-edges ^Group [^DelaunayBuilder builder
                        ^TriangleMesh mesh
                        ^Collection exclude]
  (JFX/edges
    (Util/edgeCoordinates mesh exclude)
    (.color builder)
    (.name builder)))

;;------------------------------------------------------------------------------

(defn make-world [^String name
                  ^List points
                  ^TriangleMesh frame]
  (let [exclude (.vertices (.cmplx frame))
        builders (map (fn [maker] (maker frame)) builder-makers)
        sites (Site/make points)
        children (doall (map #(triangulate % sites exclude) builders))
        nodes (map #(jfx-edges %1 %2 exclude) builders children)
        group (Group. ^Collection nodes)]
    (.setId group name)
    group))
