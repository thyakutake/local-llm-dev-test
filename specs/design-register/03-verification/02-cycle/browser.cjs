const assert = require("node:assert/strict");
const { chromium } = require("playwright");
const url = process.argv[2];
assert.match(url, /^http:\/\/127\.0\.0\.1:\d+$/);
const results = {};
const run = async () => {
  const browser = await chromium.launch({channel:"chrome", headless:true});
  try {
    const page = await browser.newPage({viewport:{width:1440,height:1024}});
    page.setDefaultTimeout(6500);
    const role = (name, type="button") => page.getByRole(type, {name,exact:true});
    const click = async (name, type) => {await role(name,type).click(); await page.waitForTimeout(200);};
    const select = name => click(name,"checkbox");
    const snapshot = () => page.locator("body").ariaSnapshot();
    const state = async () => (await page.request.get(url+"/api/register")).json();
    const edit = async (name,value) => {
      const input = role(name,"textbox");
      await input.click();
      await page.keyboard.press("Meta+a");
      await page.keyboard.insertText(value);
      await page.waitForTimeout(150);
    };
    const save = async () => {await click("保存"); await page.waitForTimeout(450);};
    const check = async (id, fn) => {
      try {await fn(); results[id]="passed";}
      catch(error) {results[id]="failed"; console.error(id,error.message);}
    };
    const create = async (type,name) => {
      await select(type);
      await click("登録");
      await edit("名称",name);
      await save();
      return (await state()).items.find(row=>row.name===name).id;
    };
    const group = async name => {
      await click("サブドメイン");
      await edit("名称",name);
      await save();
      return (await state()).subdomains.find(row=>row.name===name).id;
    };
    const confirm = async name => {
      await page.getByRole("alertdialog").getByRole("button",{name,exact:true}).click();
      await page.waitForTimeout(400);
    };
    const openLink = async () => {
      const pending = page.waitForEvent("popup");
      await click("資料を開く");
      const popup = await pending;
      assert.equal(popup.url(),"https://example.org/ledger");
      await popup.close();
    };
    await page.context().route("https://example.org/**", route=>route.fulfill({body:"fixture"}));
    await page.goto(url);
    await page.locator("flt-semantics-placeholder").waitFor();
    await page.locator("flt-semantics-placeholder").evaluate(el=>el.click());
    await role("サブドメイン").waitFor();
    const initial = await state();
    assert.equal(initial.items.length+initial.subdomains.length+initial.edges.length,0);
    const a=await group("A"), b=await group("B");
    const choose = id=>select("#"+id+" "+(id===a?"A":"B"));
    await choose(a);
    await check("DR-001",async()=>{
      const id=await create("画面","作成");
      await click("編集"); await edit("名称","変更"); await save();
      assert((await snapshot()).includes("#"+id+" 変更"));
      await click("削除"); await confirm("削除");
      assert(!(await state()).items.some(x=>x.id===id));
    });
    await check("DR-005",async()=>{
      const id=await create("API","資料");
      assert((await snapshot()).includes("未登録"));
      await click("編集"); await edit("設計資料URL（任意）","https://example.org/ledger"); await save();
      assert((await state()).items.some(x=>x.id===id && x.document_url==="https://example.org/ledger"));
      await openLink();
    });
    await check("DR-017",async()=>{
      for(const type of ["画面","バッチ","API","テーブル"]){
        await choose(b);
        const name="資料"+type;
        const id=await create(type,name);
        await click("編集"); await edit("設計資料URL（任意）","https://example.org/ledger"); await save();
        assert((await snapshot()).includes("#"+id+" "+name));
        await openLink();
      }
    });
    return results;
  } finally {await browser.close();}
};
run().then(result=>console.log(JSON.stringify(result))).catch(error=>{console.error(error);process.exitCode=1;});
