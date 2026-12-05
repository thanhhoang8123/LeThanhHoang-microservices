import { navigate } from './navigation.js'

function AppLink({ href, onClick, target, ...props }) {
  function handleClick(event) {
    onClick?.(event)
    if (event.defaultPrevented || event.button !== 0 || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return
    if (target && target !== '_self') return
    event.preventDefault()
    navigate(href)
  }

  return <a href={href} target={target} onClick={handleClick} {...props} />
}

export default AppLink
