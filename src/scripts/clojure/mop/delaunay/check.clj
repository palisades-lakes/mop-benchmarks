(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
;;----------------------------------------------------------------
(ns mop.delaunay.check
  {:doc     "Use JavaFX to display a delaunay triangulation."
   :author  "palisades dot lakes at gmail dot com"
   :version "2026-12-08"}

  (:require
   [mop.delaunay :as md])
  (:import
   [java.util Collection]
   [javafx.scene Group]
   [mop.java.geom.mesh TriangleMesh]
   [mop.java.geometry Generators]
   [mop.java.geometry.delaunay Util]
   [mop.java.jfx JfxWorld]
   [mop.java.numbers Doubles]
   [mop.java.prng PRNG]))
;;----------------------------------------------------------------
;; call mvn install && cljfx src\scripts\clojure\mop\delaunay\check.clj
;;----------------------------------------------------------------
(def builder-makers
  [md/make-jts
   ;md/make-hedge
   ;md/make-qedge
   ;md/make-gg4
   ;md/make-robust-cdsbw
   md/make-cdsbw
   ])
   ;;----------------------------------------------------------------
(defn make-world []
  (let [name "check"
        pointGenerator (Generators/vectorD2Generator
                         (Doubles/uniformGenerator
                           (PRNG/well44497b "seeds/Well44497b-2019-01-11.txt")
                           0.0 1.0))
        nsites (* 4 #_128)
        sites (repeatedly nsites #(.next pointGenerator))
        frame (Util/triangleFrame ^Iterable sites)
        builders (map (fn [maker] (maker frame)) builder-makers)
        exclude #{}#_(.vertices (.cmplx frame))
        sites (Util/siteMap (into #{} sites))
        children (doall (map #(md/triangulate % sites) builders))
        nodes (map #(md/jfx-edges %1 %2 exclude) builders children)
        group (Group. ^Collection nodes)]
    (doseq [child children]
      (println (count (.faces (.cmplx ^TriangleMesh child)))))
    (.setId group name)
    group))
; ;;----------------------------------------------------------------
(System/setProperty "glass.win.uiScale" "2")
(JfxWorld/setWorldBuilder make-world)
(JfxWorld/launch JfxWorld (make-array String 0))
