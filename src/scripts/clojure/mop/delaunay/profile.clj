(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;----------------------------------------------------------------
(ns mop.delaunay.profile
  {:doc     "Use JavaFX to display a delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-18"}

  (:require
   [mop.delaunay :as md])
  (:import
   [clojure.lang IFn]
   [java.util List]
   [mop.java.geom.mesh TriangleMesh]
   [mop.java.geometry Generators]
   [mop.java.geometry.delaunay Site Util]
   [mop.java.geometry.delaunay.cdsbw CDSBWDelaunayBuilder StDirLocator]
   [mop.java.geometry.triangle TriangleD2BF2 TriangleD2Eager]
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
      ^List points (repeatedly nsites #(.next pointGenerator))
      ;;^List points (sort points)
      ^TriangleMesh frame (Util/triangleFrame points)
      exclude (.vertices (.cmplx frame))
      ^CDSBWDelaunayBuilder
      builder (CDSBWDelaunayBuilder/make
                ^IFn (fn [two-simplex embedding]
                       (TriangleD2Eager/from two-simplex embedding)
                       #_(TriangleD2BF2/from two-simplex embedding)
                       )
                ^IFn (fn [] (StDirLocator/make)))
      _ (.initialize builder frame)
      sites (Site/make points)
      mesh (md/triangulate builder sites exclude)]

  (println (count (.faces ^TriangleMesh mesh))))
