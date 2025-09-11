// Lenguaje: TypeScript (Node) | Propósito: Prepend cabeceras sin romper sintaxis | Fecha: 11-09-2025
import fs from 'fs'
import path from 'path'
const ROOT = process.argv[2] || process.cwd()
const TODAY = new Date().toLocaleDateString('es-ES')
const exts: Record<string,string> = {
  '.ts':'ts', '.tsx':'tsx', '.js':'js', '.java':'java', '.css':'css',
  '.yaml':'yaml', '.yml':'yaml', '.sql':'sql', '.properties':'properties', '.xml':'xml', '.ps1':'ps1'
}
const skip = new Set(['.json','.md','.env','.lock','.map'])
const start: Record<string,string> = { ts:'//', tsx:'//', js:'//', java:'//', css:'/*', yaml:'#', sql:'--', properties:'#', xml:'<!--', ps1:'#' }
const end: Record<string,string> = { css:' */', xml:' -->' }

function header(lang:string, purpose:string) {
  const s = start[lang] || '//', e = end[lang] || ''
  const pad = (t:string)=> e ? ` ${t} ` : ` ${t}`
  return `${s}${pad(`Lenguaje: ${lang.toUpperCase()} | Propósito: ${purpose} | Fecha: ${TODAY}`)}${e}\n`
}

function run(dir:string) {
  for (const f of fs.readdirSync(dir)) {
    const p = path.join(dir,f); const st = fs.statSync(p)
    if (st.isDirectory()) { if (!['node_modules','.git','dist','build','target','.idea','.vscode'].includes(f)) run(p); continue }
    const ext = path.extname(p); if (skip.has(ext)) continue
    const lang = exts[ext]; if (!lang) continue
    let content = fs.readFileSync(p,'utf8')
    if (content.startsWith('# Lenguaje:') || content.startsWith('// Lenguaje:') || content.startsWith('/* Lenguaje:') || content.startsWith('<!-- Lenguaje:')) continue
    const shebang = content.startsWith('#!') ? content.split('\n')[0]+'\n' : ''
    const body = shebang ? content.substring(shebang.length) : content
    const purpose = 'Archivo del proyecto KM VIP'
    fs.writeFileSync(p, (shebang||'') + header(lang, purpose) + body, 'utf8')
  }
}
run(ROOT)