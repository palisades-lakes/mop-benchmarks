(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;----------------------------------------------------------------
(ns mop.delaunay.check
  {:doc     "Use JavaFX to display a delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-17"}

  (:require
   [mop.commons.time :as mct]
   [mop.delaunay :as md])
  (:import
   [java.util Collection List]
   [javafx.scene Group]
   [mop.java.geometry Generators]
   [mop.java.geometry.delaunay Site Util]
   [mop.java.geometry.delaunay.cdsbw CDSBWDelaunayBuilder]
   [mop.java.jfx JfxWorld]
   [mop.java.numbers Doubles]
   [mop.java.prng PRNG]))
;;----------------------------------------------------------------
;; call mvn -q install && cljfx src\scripts\clojure\mop\delaunay\check.clj
;;----------------------------------------------------------------

(def builder-makers
  (concat
    (md/cdsbw-builders CDSBWDelaunayBuilder/LOCATOR_BUILDERS)
    md/edge-builders))

;;----------------------------------------------------------------

(defn make-world []
  (mct/seconds "make-world"
    (let [name "check"
          pointGenerator (Generators/vectorD2Generator
                           (Doubles/uniformGenerator
                             (PRNG/well44497b "seeds/Well44497b-2019-01-11.txt")
                             0.0 1.0))
          nsites (* 512)
          ^List points (repeatedly nsites #(.next pointGenerator))
          frame (Util/triangleFrame points)
          exclude (.vertices (.cmplx frame))
          builders (map (fn [maker] (maker frame)) builder-makers)
          sites (Site/make points)
          children (doall (map #(md/triangulate % sites exclude) builders))
          nodes (map #(md/jfx-edges %1 %2 exclude) builders children)
          group (Group. ^Collection nodes)]
      (.setId group name)
      group)))

;;----------------------------------------------------------------
(System/setProperty "glass.win.uiScale" "4")
(JfxWorld/setWorldBuilder make-world)
(JfxWorld/launch JfxWorld (make-array String 0))
