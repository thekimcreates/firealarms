// NBG-12LX artwork. The housing uses (60, 75) as its origin, in millimetres.
// The second set of graphics belongs to the moving handle.
const sharp = require('sharp');
const path = require('node:path');
const dest = path.resolve(__dirname, '../src/main/resources/assets/systemsensor/textures/entity/nbg_12lx.png');
const rect = (x,y,w,h,r,c) => `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="${r}" fill="${c}"/>`;
const circle = (x,y,r,c) => `<circle cx="${x}" cy="${y}" r="${r}" fill="${c}"/>`;
const text = (x,y,size,label,color='#fffdfa',stretch=1) =>
  `<text font-family="Liberation Sans, sans-serif" font-weight="bold" font-size="${size}" text-anchor="middle" fill="${color}" transform="translate(${x} ${y}) scale(${stretch} 1)">${label}</text>`;
const gradient = (id,colors,angle=90) => `<linearGradient id="${id}" gradientTransform="rotate(${angle} .5 .5)">` +
  colors.map((c,i)=>`<stop offset="${i/(colors.length-1)}" stop-color="${c}"/>`).join('')+'</linearGradient>';
const opening = 'M24.5 45.2H95.5V94Q95.5 100 89 101L60 105.9L31 101Q24.5 100 24.5 94Z';
const defs = '<defs>' +
    gradient('face',['#d11a18','#ee302d','#d51b1a','#ba1014'],28)+
    gradient('paddle',['#191619','#393337','#242225','#141317'])+
    gradient('well',['#100e11','#211922','#140e11','#2c2427'])+
    gradient('moulding',['#696065','#363137','#231e21','#16151a'])+
    gradient('lock',['#110f13','#565257','#0f1014','#26272d','#0e0f12'],50)+
    gradient('gold',['#c7933b','#ffdb8e','#8b663a'],12)+
    `<mask id="aperture">${rect(0,0,120,150,0,'white')}<path d="${opening}" fill="black"/></mask></defs>`;

// Raised, rounded FIRE letters. The thin dark outline is the recess around the white plastic.
const fire = 'M24 37V14.8H36.4M24 25H34 M47.9 14.8V37 M58.4 37V14.8H67.7A6.1 6.1 0 0 1 67.7 27H58.4M65 27L71.5 37 M95.5 14.8H83.2V37H95.5M83.2 25.6H92.7';
let face = '<g mask="url(#aperture)">'+ rect(3,2,114,146,5,'url(#face)')+
    rect(9,6.7,102,136.6,6.5,'#fff9f5')+rect(11.45,9.15,97.1,131.7,4.4,'url(#face)')+
    `<g fill="none" stroke-linecap="round" stroke-linejoin="round"><path d="${fire}" stroke="#91141c" stroke-width="6.6"/><path d="${fire}" stroke="#ff7772" stroke-width="4.9"/><path d="${fire}" stroke="#ffffff" stroke-width="4.2"/></g>`+
    `<path d="${opening}" stroke="white" stroke-linejoin="round" stroke-width="4.3"/></g>`;
// Manufacturer badge and the two lock symbols flanking the key cylinder.
face += rect(16.2,115.1,55,20.7,3.5,'#f03c34')+rect(16.4,115.3,54.6,20.2,3.3,'#c40e14')+
    circle(23.8,122.6,4.7,'white')+circle(23.8,122.6,4.13,'#c40e14')+circle(23.8,122.6,3.55,'white')+
    '<path d="M22.25 126V121L25.35 124V119" stroke="#c40e14" stroke-width="1.05" fill="none"/>'+
    text(49.2,124.75,6.0,'NOTIFIER','#ffffff',1.29)+text(44.4,131,5.2,'by Honeywell')+
    '<g fill="none" stroke="#ffffff" stroke-width=".9"><path d="M101.6 118v-.9a1.37 1.37 0 0 1 2.74 0v1.6M102 137v-1a1.23 1.23 0 0 1 2.46 0v1M104.8 132Q106 128 105 123"/></g>'+
    rect(103.8,117.8,4.1,2.4,.2,'white')+rect(101.2,136.7,4.1,2.25,.2,'white')+
    '<path fill="white" d="M105 121L103.7 123.4L106.6 123.2ZM104.5 133.5L103.4 131.1L106 131.7Z"/>';
// Recess behind the sliding handle. This portion is only visible when latched.
let well = rect(126,68,78,69,7,'url(#well)') +
    text(165,77.9,8.8,'ACTIVATED','#ffdd27',1.05)+
    '<path d="M143 118H187L165 126Z" fill="#4f2429"/><path d="M143 117H187L165 125Z" fill="#130f11"/>';
let handle = rect(127,3,76,58,0,'url(#paddle)') + rect(133,5.8,64,27,2.5,'#51494c') +
    rect(133.6,6,62.8,26.2,1.9,'url(#paddle)')+
    text(157,22.1,7.4,'PUSH') + text(179,22.1,7.4,'IN')+text(165,30.4,7.25,'PULL DOWN')+
    '<path d="M138 17H140V25.6H141.6L139 30L136.4 25.6H138ZM190 17H192V25.6H193.6L191 30L188.4 25.6H190Z" fill="white"/>'+
    rect(136,35,58,8,1.4,'#100f12')+rect(137.7,36.3,54.6,6,1,'#332326')+
    '<path d="M131.4 14.2V43Q131.4 50 138 50H192Q198.6 50 198.6 43V14.2" stroke="#fff" stroke-width="2.1" fill="none"/>';
// Uncontracted Braille cells, numbered top to bottom in the two columns.
function dots(label, y) {
  const cells={p:'1234',u:'136',s:'234',h:'125',i:'24',n:'1345',l:'123',d:'145',o:'135',w:'2456',' ':''};
  let svg='';
  for (const [index,letter] of [...label].entries()) {
    for(const n of cells[letter]) {
      const x=165+(index-(label.length-1)/2)*5.1+(n>3?1:-1);
      const row = y+(n-1)%3*1.72;
      svg += circle(x,row+.13,.61,'#080708')+circle(x,row-.15,.52,'#524849');
    }
  }
  return svg;
}
handle += dots('push in',9.8)+dots('pull down',37.6);
// Separate islands for the finger ledge, key barrel, LED and additive glow.
let detail = rect(126,140,78,15,0,'url(#moulding)');
for(let i=0;i<27;i++) for(let j=0;j<3;j++)
  detail+=circle(138+i*2.1,145+j*2,.49,'#17151b');
detail += circle(230,25,13,'url(#lock)')+circle(230,25,10.2,'#151518')+
    circle(230,25,9,'#49454b')+circle(230,25,8.6,'#1e1d22')+
    circle(230,25,3.1,'#3e393a')+circle(230,25,2.7,'#111014')+
    rect(228.6,19.5,2.8,10.7,.55,'#08080b')+rect(229,20.5,2,2.4,.12,'url(#gold)')+
    '<path d="M230.1 23.2v2.2h-.7v3.6" fill="none" stroke="#7e7257" stroke-width=".51"/>'+
    rect(245,0,11,11,0,'white');
let glow=rect(208,52,44,44,0,'black');
for(let i=19;i>=1;i--) {
    const v=Math.round(255*Math.min(1,Math.pow(1-i/20,3)*1.78));
    glow+=circle(230,74,i,`rgb(${v},${v},${v})`);
}
const atlas=`<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 256 256" width="1536" height="1536">${defs+face+well+handle+detail+glow}</svg>`;
sharp(Buffer.from(atlas)).png().toFile(dest).catch(err=>{console.error(err);process.exitCode=1;});
