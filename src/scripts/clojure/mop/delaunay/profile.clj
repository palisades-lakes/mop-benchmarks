(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;----------------------------------------------------------------
(ns mop.delaunay.profile
  {:doc     "Use JavaFX to display a delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-08"}

  (:require
   [mop.commons.time :as mct]
   [mop.delaunay :as md])
  (:import
   [java.util Map]
   [mop.java.cmplx SimplicialComplex2D]
   [mop.java.geom.mesh TriangleMesh]
   [mop.java.geometry Generators]
   [mop.java.geometry.delaunay DelaunayBuilder Util]
   [mop.java.numbers Doubles]
   [mop.java.prng PRNG]))
;;----------------------------------------------------------------
;; call mvn install && cljy src\scripts\clojure\mop\delaunay\profile.clj
;;----------------------------------------------------------------
(def builder-makers
  [#_md/make-jts
   #_md/make-hedge
   #_md/make-qedge
   #_md/make-gg4
   md/make-cdsbw
   #_md/make-robust-cdsbw])
   ;;----------------------------------------------------------------
(defn triangulate ^TriangleMesh [^DelaunayBuilder builder
                                 ^Map sites]
  (mct/seconds (str "prepareSites " (.name builder))
    (.prepareSites builder sites))
  (mct/seconds (str "insertPreparedSites " (count sites))
    (.insertPreparedSites builder))
  (mct/seconds "emitMesh"
    (let [^TriangleMesh mesh (.emitMesh builder)
          ^SimplicialComplex2D cmplx (.cmplx mesh)]
      (println "nvertices: " (count (.vertices cmplx)))
      (println "nfaces: " (count (.faces cmplx)))
      mesh)))
;;----------------------------------------------------------------
(defn triangulations []
  (let [pointGenerator (Generators/vectorD2Generator
                         (Doubles/uniformGenerator
                           (PRNG/well44497b "seeds/Well44497b-2019-01-11.txt")
                           0.0 1.0))
        nsites (* 1024 1024)
        ^Iterable sites
        (repeatedly nsites #(.next pointGenerator))
        frame (Util/triangleFrame sites)
        builders (map (fn [maker] (maker frame)) builder-makers)
        sites (Util/siteMap (into #{} sites))]
    (doseq [b builders]  (triangulate b sites))))
;;----------------------------------------------------------------
(triangulations)
