/*
 * 单据打印公共工具(入库单/出库单等业务单据打印共用)
 *
 * 使用方式:
 * 1. 页面打印区域根节点使用 .print-doc 系列 class 排版(样式见 PRINT_DOC_CSS);
 * 2. 预览确认后调用 printElement(打印区域DOM元素) 调起浏览器打印。
 *
 * 预览弹窗与打印 iframe 共用同一份 PRINT_DOC_CSS(模块加载时注入主文档),
 * 保证"预览即打印所得", 样式只维护一处。
 */

/*
 * 单据打印样式: A4 横向(单据明细列多, 横向排版更舒展) + 黑色系纸质友好配色
 * 所有 class 以 print-doc 为前缀做命名空间, 避免污染页面其他元素
 */
const PRINT_DOC_CSS = `
@page { size: A4 landscape; margin: 12mm; }
.print-doc { width: 100%; box-sizing: border-box; color: #1f2d3d; font-size: 13px; line-height: 1.7; background: #fff; }
/* ==== 单头 ==== */
.print-doc-title { margin: 0 0 8px; text-align: center; font-size: 24px; font-weight: 700; letter-spacing: 10px; text-indent: 10px; font-family: "SimSun", "Songti SC", serif; }
.print-doc-no { display: flex; justify-content: space-between; margin-bottom: 10px; font-size: 13px; color: #333; }
.print-doc-info { display: grid; grid-template-columns: repeat(4, 1fr); gap: 2px 16px; margin-bottom: 12px; padding: 8px 10px; border: 1px solid #444; }
.print-doc-label { color: #666; }
.print-doc-value { font-weight: 600; color: #1f2d3d; }
/* ==== 明细表格 ==== */
.print-doc-table { width: 100%; border-collapse: collapse; table-layout: fixed; }
.print-doc-table th, .print-doc-table td { border: 1px solid #444; padding: 5px 6px; font-size: 12px; text-align: center; word-break: break-all; }
.print-doc-table th { background: #eee; font-weight: 600; }
.print-doc-table td.left { text-align: left; }
/* 列宽辅助类: 序号等极窄列 / 单位数量等窄列 / 日期类中等列 */
.print-doc-table .c-xs { width: 36px; }
.print-doc-table .c-sm { width: 56px; }
.print-doc-table .c-md { width: 84px; }
/* ==== 签字栏 ==== */
.print-doc-sign { display: flex; justify-content: space-between; gap: 16px; margin-top: 36px; padding: 0 4px; }
.print-doc-sign-item { white-space: nowrap; font-size: 13px; }
.print-doc-sign-line { display: inline-block; width: 72px; height: 15px; border-bottom: 1px solid #1f2d3d; vertical-align: bottom; }
`

/*
 * 将打印样式注入主文档(幂等): 预览弹窗内的 .print-doc 区域直接按打印样式渲染
 */
if (!document.getElementById('print-doc-style')) {
  const style = document.createElement('style')
  style.id = 'print-doc-style'
  style.textContent = PRINT_DOC_CSS
  document.head.appendChild(style)
}

/**
 * 打印指定 DOM 元素(单据打印区域)
 * 将元素 outerHTML 与 PRINT_DOC_CSS 组装成独立 HTML 写入离屏 iframe 后调起浏览器打印,
 * 只打印该区域, 页面其余内容(弹窗按钮/遮罩等)不会进入打印页
 * @param el 打印区域根节点(带 print-doc 系列 class 的元素)
 */
export function printElement(el) {
  if (!el) return
  //离屏隐藏 iframe, 不影响页面布局(零尺寸 + 移出视口)
  const iframe = document.createElement('iframe')
  iframe.style.cssText = 'position:fixed;left:-9999px;top:0;width:0;height:0;border:0;'
  document.body.appendChild(iframe)

  const win = iframe.contentWindow
  const doc = win.document
  doc.open()
  doc.write('<!DOCTYPE html><html><head><meta charset="utf-8"><title>单据打印</title>'
      + '<style>' + PRINT_DOC_CSS + '</style></head>'
      + '<body style="margin:0">' + el.outerHTML + '</body></html>')
  doc.close()

  //打印结束后清理 iframe: 主流浏览器在打印流程结束时触发 afterprint
  let removed = false
  const removeIframe = () => {
    if (removed) return
    removed = true
    iframe.remove()
  }
  win.addEventListener('afterprint', removeIframe)

  /*
   * 单据为纯文本表格, 无图片等异步资源, 文档写入后即可打印;
   * 阻塞型浏览器 print() 会阻塞至打印对话框关闭, 返回后延时兜底清理(与 afterprint 幂等互斥)
   */
  win.focus()
  win.print()
  setTimeout(removeIframe, 1000)
}
