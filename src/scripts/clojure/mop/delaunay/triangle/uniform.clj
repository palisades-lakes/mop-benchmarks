(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;----------------------------------------------------------------
(ns mop.delaunay.triangle.uniform
  {:doc     "Use JavaFX to display a delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-04"}

  (:require
   [mop.delaunay :as md])
  (:import
   [java.util Collection]
   [javafx.scene Group]
   [mop.java.geometry Generators]
   [mop.java.geometry.delaunay Util]
   [mop.java.jfx JfxWorld]
   [mop.java.numbers Doubles]
   [mop.java.prng PRNG]))
;;----------------------------------------------------------------
;; call mvn -q -DskipTests=true install && cljfx src\scripts\clojure\mop\delaunay\triangle\uniform.clj
;;----------------------------------------------------------------
(defn make-world []
    (let [pointGenerator (Generators/vectorD2Generator
                           (Doubles/uniformGenerator
                             (PRNG/well44497b "seeds/Well44497b-2019-01-11.txt")
                             0.0 1.0))
          nsites (* 64 #_1024)
          sites (repeatedly nsites #(.next pointGenerator))
          frame (Util/triangleFrame ^Iterable sites)
          sites (Util/siteMap (into #{} sites))
          builders (map (fn [maker] (maker frame)) md/builder-makers)
          exclude (.vertices (.cmplx frame))
          children (map #(md/jfx-edges % sites exclude) builders)
          group (Group. ^Collection children)]
      (.setId group "triangle-uniform")
      group))
; ;;----------------------------------------------------------------
  (System/setProperty "glass.win.uiScale" "2")
  (JfxWorld/setWorldBuilder make-world)
  (JfxWorld/launch JfxWorld (make-array String 0))
