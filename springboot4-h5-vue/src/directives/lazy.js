/**
 * 图片懒加载指令
 */

export default {
  mounted(el, binding) {
    const observer = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            const img = entry.target
            const src = binding.value
            
            if (src) {
              img.src = src
              img.classList.add('loaded')
            }
            
            observer.unobserve(img)
          }
        })
      },
      {
        rootMargin: '50px' // 提前50px开始加载
      }
    )
    
    observer.observe(el)
  }
}

