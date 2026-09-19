import { useIntersectionObserver } from '@vueuse/core'
import placeholderImage from '../assets/image/OIP-C.png'

const lazyImageDirective = {
  mounted(el, binding) {
    console.log(binding,"头像")
    const realSrc = binding.value

    el.src = placeholderImage //占位图
    el.dataset.src = realSrc //实际路径
    el.classList.add('lazy-image')

    const loadImage = (src) => {
      const img = new Image()

      img.onload = () => {


        el.src = img.src
        delete el.dataset.src

      }

      img.onerror = () => {

        delete el.dataset.src

      }

      img.src = src

    }

    const { stop } = useIntersectionObserver(
      el,
      ([entry]) => {
        if (entry.isIntersecting) {
          const src = el.dataset.src

          if (src) {
            loadImage(src)
          }

          stop()
        }
      },
      {
        root: null,
        rootMargin: '50px 0px',
        threshold: 0.01
      }
    )
  }
}

export default lazyImageDirective
