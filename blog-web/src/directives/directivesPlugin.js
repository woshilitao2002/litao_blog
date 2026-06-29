import lazyImage from './lazyImage'
import bgLazy from './bgLazy'
export default {
  install(app){
      app.directive('img-lazy',lazyImage)
      app.directive('bg-lazy',bgLazy)
  }
}