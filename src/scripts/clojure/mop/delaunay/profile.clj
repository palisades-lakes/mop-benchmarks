(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;----------------------------------------------------------------
(ns mop.delaunay.profile
  {:doc     "Use JavaFX to display a delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-11"}

  (:require
   [mop.delaunay :as md])
  (:import
   [mop.java.geom.mesh TriangleMesh]
   [mop.java.geometry Generators]
   [mop.java.geometry.delaunay Util]
   [mop.java.numbers Doubles]
   [mop.java.prng PRNG]))
;;----------------------------------------------------------------
;; call mvn -q install && cljy src\scripts\clojure\mop\delaunay\profile.clj
;;----------------------------------------------------------------
(let [pointGenerator (Generators/vectorD2Generator
                       (Doubles/uniformGenerator
                         (PRNG/well44497b "seeds/Well44497b-2019-01-11.txt")
                         0.0 1.0))
      nsites (* 16 1024 1024)
      sites (repeatedly nsites #(.next pointGenerator))
      frame (Util/triangleFrame ^Iterable sites)
      exclude (.vertices (.cmplx frame))
      builder (md/make-robust frame)
      sites (Util/siteMap (into #{} sites))
      mesh (md/triangulate builder sites exclude)]
  (println (count (.faces ^TriangleMesh mesh))))
