import { useIntersectionObserver } from '@vueuse/core'
export default{
  mounted(el,bind){
 const { stop } = useIntersectionObserver(el,([entry]) => {
  if(entry.isIntersecting)
  {

 el.src=bind.value
    stop()

  }

 })
  }
}