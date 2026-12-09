/**
 * 把 axios（responseType: 'blob'）的响应保存成文件。
 * 后端通过 Content-Disposition 的 filename*=UTF-8'' 返回中文文件名。
 */
export function saveBlobResponse(response, fallbackName) {
  const disposition = response.headers?.['content-disposition'] || ''
  const star = /filename\*=UTF-8''([^;]+)/i.exec(disposition)
  const plain = /filename="?([^";]+)"?/i.exec(disposition)
  let name = ''
  if (star?.[1]) {
    try {
      name = decodeURIComponent(star[1])
    } catch {
      name = star[1]
    }
  } else if (plain?.[1]) {
    name = plain[1]
  }

  const blob = new Blob([response.data], {
    type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
  })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = name || fallbackName
  a.style.display = 'none'
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  // 立即 revoke 可能让部分浏览器取消下载，延迟释放更稳妥
  setTimeout(() => URL.revokeObjectURL(url), 1000)
}
