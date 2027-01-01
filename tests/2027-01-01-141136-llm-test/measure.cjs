const {chromium} = require('playwright');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const base = 'http://127.0.0.1:18778';
const median = values => {
  const sorted = [...values].sort((a,b)=>a-b);
  return (sorted[9]+sorted[10])/2;
};
(async()=>{
  const browser = await chromium.launch({channel:'chrome',headless:true});
  try {
    const page = await browser.newPage({viewport:{width:1280,height:900}});
    page.setDefaultTimeout(10000);
    await page.goto(base);
    await page.locator('flt-semantics-placeholder').evaluate(el=>el.click());
    const state = await (await page.request.get(base+'/api/register')).json();
    const screen = state.items.find(row=>row.kind==='screen');
    assert(screen);
    const samples = [];
    for(let index=0; index<23; index++){
      await page.getByRole('checkbox',{name:'API',exact:true}).click();
      const start = performance.now();
      await page.getByRole('checkbox',{name:'画面',exact:true}).click();
      await page.getByRole('group',{name:new RegExp('#'+screen.id+' '+screen.name)}).waitFor();
      await page.evaluate(()=>new Promise(resolve=>requestAnimationFrame(()=>requestAnimationFrame(resolve))));
      const display = performance.now()-start;
      const response = await page.request.get(base+'/api/dependencies/'+screen.id);
      const timing = response.headers()['server-timing'];
      assert(timing && timing.startsWith('trace;dur='));
      const computation = Number(timing.split('=')[1]);
      assert(Number.isFinite(computation));
      if(index>=3) samples.push({display,computation});
    }
    const result = {unit:'ms',warmups:3,samples,displayMedian:median(samples.map(s=>s.display)),
      computationMedian:median(samples.map(s=>s.computation)),browser:browser.version(),
      method:'Playwright click on screen list from API list through two animation frames, server trace only'};
    fs.writeFileSync('baseline-ui.json',JSON.stringify(result,null,2)+'\n');
    console.log(result.displayMedian,result.computationMedian);
  } finally {await browser.close()}
})()
