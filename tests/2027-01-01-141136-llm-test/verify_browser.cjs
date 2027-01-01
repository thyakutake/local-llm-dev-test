const {chromium}=require('playwright');
const assert=require('node:assert/strict');
(async()=>{const browser=await chromium.launch({channel:'chrome',headless:true});try{
const page=await browser.newPage({viewport:{width:1280,height:900}});
page.setDefaultTimeout(3500);
const url=process.env.REGISTER_URL || 'http://127.0.0.1:18778';
const snapshot=()=>page.locator('body').ariaSnapshot();
const click=async (name,role='button')=>{await page.getByRole(role,{name,exact:true}).click();await page.waitForTimeout(250)};
const edit=async (name,value)=>{const input=page.getByRole('textbox',{name,exact:true});await input.click();await page.waitForTimeout(350);await page.keyboard.insertText(value);await page.waitForTimeout(200)};
const save=async()=>{await click('保存');await page.waitForTimeout(500)};
const select=async name=>click(name,'checkbox');
const start=async()=>{assert.match(url,/^http:\/\/127\.0\.0\.1:\d+$/);await page.goto(url);await page.locator('flt-semantics-placeholder').waitFor();await page.locator('flt-semantics-placeholder').evaluate(el=>el.click());await page.getByRole('button',{name:'サブドメイン'}).waitFor()};
await start();
try{
const state=async()=>await (await page.request.get(url+'/api/register')).json();
const initial=await state();
assert.equal(initial.items.length+initial.subdomains.length,0,'Use an empty test database');
const group=async name=>{await click('サブドメイン');await edit('名称',name);await save();return (await state()).subdomains.find(x=>x.name===name).id};
const a=await group('Group A'), b=await group('Group B');
const choose=async id=>select('#'+id+' '+(id===a?'Group A':'Group B'));
const add=async (type,name)=>{await select(type);await click('登録');await edit('名称',name);await save();return (await state()).items.find(x=>x.name===name).id};
await choose(a);
const screen=await add('画面','Screen A');
const api=await add('API','API A');
await select('画面');
const link=async target=>{await click('依存先を登録');await click('依存先');await click(target,'menuitem');await save()};
await link('API #'+api+' API A');
await select('API');await click('編集');await page.getByRole('button',{name:/所属サブドメイン/}).click();await click('Group B','menuitem');
await edit('設計資料URL（任意）','https://example.org/a');await save();
assert.equal((await state()).items.find(x=>x.id===api).subdomain_id,b);
await choose(b);assert((await snapshot()).includes('#'+api+' API A'));
const table=await add('テーブル','Table T');
await select('API');await link('API #'+api+' API A');await link('テーブル #'+table+' Table T');
await select('全体');await select('画面');await click('依存関係一覧');
const paths=await snapshot();assert(paths.includes('循環参照'));assert(paths.includes('#'+table+' Table T 間接 参照'));await click('閉じる');
await select('テーブル');await click('削除');assert((await snapshot()).includes('削除できません'));await click('閉じる');
await select('API');
for(const label of ['API A → #'+api+' API A','API A → #'+table+' Table T']){
 await click('依存関係一覧');await page.getByRole('group',{name:new RegExp(label)}).getByRole('button',{name:'解除'}).click();await page.waitForTimeout(650)
}
await select('画面');await click('依存関係一覧');await click('解除');await page.waitForTimeout(650);
const remove=async()=>{await click('削除');await page.getByRole('alertdialog').getByRole('button',{name:'削除'}).click();await page.waitForTimeout(650)};
await remove();await select('API');await remove();await select('テーブル');await remove();
for(const id of [a,b]){await choose(id);await remove()}
const end=await state();assert.equal(end.subdomains.length+end.items.length+end.edges.length,0);
console.log('Browser checks passed: creation, move, cycle, indirect dependency, protected deletion, cleanup');
}catch(e){console.log((await snapshot()).slice(0,900));throw e}
}finally{await browser.close()}})()
