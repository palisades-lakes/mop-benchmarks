(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;----------------------------------------------------------------
(ns mop.delaunay.profile
  {:doc     "Use JavaFX to display a delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-16"}

  (:require
   [mop.delaunay :as md])
  (:import
   [clojure.lang IFn]
   [mop.java.geom.mesh TriangleMesh]
   [mop.java.geometry Generators]
   [mop.java.geometry.delaunay Util]
   [mop.java.geometry.delaunay.cdsbw CDSBWDelaunayBuilder LFDQLocator]
   [mop.java.geometry.triangle TriangleD2BF2]
   [mop.java.numbers Doubles]
   [mop.java.prng PRNG]))
;;----------------------------------------------------------------
;; call mvn -q install && cljy src\scripts\clojure\mop\delaunay\profile.clj
;;----------------------------------------------------------------
(let [pointGenerator (Generators/vectorD2Generator
                       (Doubles/uniformGenerator
                         (PRNG/well44497b "seeds/Well44497b-2019-01-11.txt")
                         0.0 1.0))
      nsites (* 1 1024 1024)
      sites (repeatedly nsites #(.next pointGenerator))
      ^TriangleMesh frame (Util/triangleFrame ^Iterable sites)
      exclude (.vertices (.cmplx frame))
      sites (Util/siteMap (into #{} sites))
      ^CDSBWDelaunayBuilder
      builder (CDSBWDelaunayBuilder/make
                ^IFn (fn [two-simplex embedding]
                       (TriangleD2BF2/from two-simplex embedding))
                ^IFn (fn [b] (LFDQLocator/make b)))
      _ (.initialize builder frame)

      mesh (md/triangulate builder sites exclude)]

  (println (count (.faces ^TriangleMesh mesh))))
