// Procedural artwork for the device. Run with Node and sharp (npm install --no-save sharp).
const sharp = require("sharp");
const root = __dirname + "/../src/main/resources/assets/systemsensor/";
const rect = (x,y,w,h,r,c) => `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="${r}" fill="${c}"/>`;
const circle = (x,y,r,c) => `<circle cx="${x}" cy="${y}" r="${r}" fill="${c}"/>`;
const gradient = (name, kind, colors) => `<${kind}Gradient id="${name}" x2="0" y2="1">` +
    colors.map(([t,c,a=1]) => `<stop offset="${t}" stop-color="${c}" stop-opacity="${a}"/>`).join("") +
    `</${kind}Gradient>`;
const defs = "<defs>" +
    gradient("red","linear",[[0,"#f24c46"],[.15,"#db1f28"],[.67,"#cc1322"],[1,"#ac101b"]]) +
    gradient("white","linear",[[0,"#ffffff"],[.15,"#f5f6f7"],[.67,"#eff1f2"],[1,"#d5d9dd"]]) +
    gradient("glass","radial",[[0,"#fefbdb"],[.41,"#f3e4d0"],[.47,"#756066"],[.53,"#fff"],[.61,"#942f28"],
        [.66,"#f9ffff"],[.78,"#d9e2e5"],[.83,"#5d4a47"],[.89,"#c8bfc1"],[.97,"#645253"],[1,"#3c2120"]]) +
    gradient("prism","linear",[[0,"#b9adaf"],[.07,"#fff"],[.24,"#abb7c0"],[.33,"#f9feff"],[.68,"#fdfbf4"],[.9,"#9e9ca1"],[1,"#fff"]]) +
    gradient("flare","radial",[[0,"#ffffff"],[.16,"#fffcf5"],[.25,"#fff6db"],[.36,"#8e837c"],[.52,"#493935"],[.75,"#160e09"],[1,"#000000"]]) +
    "</defs>";

// In the front projection one SVG unit is one millimetre. Origin at (60,72).
function slot(x,y,h,open) {
    const top=y-h/2;
    return rect(x-1.4,top+0.45,2.8,h,1.35,"#ec5551") +
        rect(x-1.4,top-0.25,2.8,h,1.35,open?"#4f0b14":"#9a111a") +
        rect(x-1.12,top+0.22,2.24,h-0.45,1.1,open?"#1c0b12":"#e04a43");
}
function wall(horn) {
    let front = rect(0,0,121,145,0,"url(#red)");
    front += rect(20,12,80,119,19,"#99101b") + rect(21,13,78,117,18,"#c31622");
    front += rect(27,19,66,106,12,"#ec4142") + rect(27.5,19.5,65,105,11.5,"url(#red)");
    for(let col=-6;col<=6;col++) {
        const odd = Math.abs(col)%2;
        const x=60+4.03*col;
        for(let row=0;row<12;row++) {
            let y=26.7+(1-odd)*3.96+row*7.96;
            if(y>118 || Math.hypot(x-60,y-87.5)<26.4) continue;
            const open = horn && Math.abs(col+1)+Math.abs((y-42.65)/3.98)<4.3;
            front += slot(x,y,5.25,open);
        }
        if(!odd && Math.abs(col)<6) front+=slot(x,25.2,2.6,false);
    }
    for (let x of [26.6,93.4]) for(let i=0;i<12;i++) front+=slot(x,34+i*8.05,5.1,false);
    for(let [x,y] of [[28.4,21.3],[56,15.3],[64,15.3],[91.6,21.3],[83.5,111.7]]) {
        front+=circle(x,y,2.45,"#ed534d")+circle(x,y-.2,2.24,"#96131b")+circle(x,y,1.7,x<60?"#45090f":"#d64342");
    }
    // Candela indicator, the screw recess, and the crosshead fastener.
    front += rect(41,110.7,8.2,8.6,.7,"#881019")+rect(41.5,111,7.2,4.8,.6,"#e4e0d3")+
        '<path d="M43 112.6l.9-.6v2.9m1 0h-1.8m4.1-2.9h-1.7v1.35h1.7v1.5h-1.7" fill="none" stroke="#211e1d" stroke-width=".56"/>'+
        '<path d="M52 141L55 127H65L68 141Z" fill="#8b1017"/>'+
        circle(60,133,4.65,"#590a15")+circle(60,133,3.65,"#a2413d")+
        '<path d="M60 130V136M57 133H63" stroke="#463236" stroke-width="1.65"/>';
    return front;
}
const front = wall(true);
let lens = circle(0,0,21,"url(#glass)");
for(let i=0;i<4;i++) {
    lens+=`<g transform="rotate(${i*90})"><rect x="-6.25" y="-19" width="12.5" height="18" rx="5.8" fill="url(#prism)" fill-opacity=".84" stroke="#ffffff" stroke-width=".4"/>
    <path d="M-5 -14Q0 -16 5 -14 M-5 -12 Q0 -14 5 -12" stroke="#e6f5f7" stroke-width=".8" fill="none"/></g>`;
}
lens+=rect(-7.2,-7,14.4,14,3.7,"#a89a72")+rect(-6.8,-6.65,13.6,13.3,3.3,"#fff079")+
    '<path d="M-5 -5H5L3 -3V3L5 5H-5L-3 3V-3Z" fill="#d9ccb1"/>'+
    rect(-3.1,-3.1,6.2,6.2,.4,"#827971")+rect(-2.3,-2.3,4.6,4.6,.4,"#ffe857")+
    '<path d="M-15 -6 Q-12 -15 -4 -15 M7 13 Q11 11 13 7" stroke="white" stroke-opacity=".75" stroke-width="1.15" fill="none"/>';
const letters = `<g transform="translate(129 57)" fill="#fff6ec">
    <path d="M0 0H12V3H4V5.4H10V8.5H4V13H0Z M4 16H8V29H4Z"/>
    <path fill-rule="evenodd" d="M0 32H8Q12 32 12 36.5Q12 39 9 40L13 45H8.2L5 40H4V45H0Z M4 35V37.7H7Q8 37.7 8 36.3Q8 35 7 35Z"/>
    <path d="M0 48H12V51H4V53H11V56H4V58H12V61H0Z"/></g>`;
const render = (art,view,size,path) => sharp(Buffer.from(
    `<svg xmlns="http://www.w3.org/2000/svg" width="${size}" height="${size}" viewBox="${view}">${defs}${art}</svg>`
)).png().toFile(root+path);
const label = (x,y,size,value,color,stretch=1) =>
    `<text text-anchor="middle" font-family="Liberation Sans, sans-serif" font-weight="bold" font-size="${size}" fill="${color}" transform="translate(${x} ${y}) scale(${stretch} 1)">${value}</text>`;
const screw = (x,y) => circle(x,y,5,'#f7604d') + circle(x,y-.45,4.85,'#790c12') +
    circle(x,y,3.45,'#481016') + circle(x,y,3.08,'#b85246') +
    `<path d="M${x-2.5} ${y}h5 M${x} ${y-2.5}v5" stroke="#381b1a" stroke-width="1.6"/>`;
const indicator = (x,y) => rect(x-4.6,y-3.3,9.2,8.6,.7,'#90141a') +
    rect(x-3.85,y-2.7,7.7,4.9,.5,'#e6e1d2') + label(x,y+1.25,4.6,'15','#211e1c');
const port = (x,y) => circle(x,y,2.8,'#fa5340') + circle(x,y-.3,2.5,'#a30e16') + circle(x,y,1.84,'#510a11');

function lowWall() {
    let face=rect(0,0,120,144,0,'url(#red)')+rect(20,3,80,128,11,'#aa1218')+
        rect(21.4,4.2,77.2,125.6,10,'#ec4142')+rect(22,5,76,124,9,'url(#red)');
    for(let col=-7;col<=7;col++) {
        const x=60+4.36*col;
        for(let row=0;row<13;row++) {
            const y=15.1+4.38*(Math.abs(col)%2)+8.76*row;
            if (Math.hypot(x-60,y-86)<27 || (Math.abs(col)===7 && y<25)
                 || (y>110 && Math.abs(x-44)<6) || (y>117 && Math.abs(col)>5)) continue;
            face+=slot(x,y,5.45,Math.hypot(x-60,y-34.8)<24.8);
        }
    }
    return face + port(25.3,20)+port(94.7,20)+indicator(44,117)+
        label(60,10.8,4.1,'520 Hz','#ff6254')+label(60,10.42,4.1,'520 Hz','#990f19')+
        '<path d="M52 142L55 130H65L68 142Z" fill="#8b1017"/>'+screw(60,135);
}

function outdoor() {
    let face=rect(0,0,120,150,0,'url(#red)');
    face+=rect(17.5,6,85,138,15,'#a00f19')+rect(18.5,7,83,136,14,'url(#red)');
    for(let col=-10; col<=10; col++) {
        const x=60+3.8*col;
        for(let row=0;row<18;row++) {
            const y=11.3+3.73*(Math.abs(col)%2)+7.46*row;
            if(y>139 || Math.hypot(x-60,y-93)<26.8 || (Math.abs(col)<=3 && Math.abs(y-75)>53)
                || Math.hypot(x-40,y-15)<7.5 || (Math.abs(col)>7 && Math.abs(y-75)>59))continue;
            face+=slot(x,y,5.72,Math.hypot(x-56,y-47.6)<17.8);
        }
    }
    // Two screw channels and the embossed do-not-paint symbol.
    for (const y of [11,139]) {
        face+=rect(51,y-7,18,14,3,'#850d12')+screw(60,y);
    }
    face+=indicator(44,120)+circle(40,15,6.6,'#921117')+circle(40,15,5.95,'#e32d30')+
       '<path d="M35.6 19.3L44.4 10.6M37 13H42V15H37ZM42 14H43V16H40V19" stroke="#a7111d" stroke-width="1.05" fill="none"/>';
    // Back box side panels with a knockout and rectangular cable entry.
    face+=rect(184,52,48,72,0,'url(#red)')+circle(207,103,11.6,'#f44239')+
        circle(207,102.4,11.5,'#8a1016')+circle(207,102.7,10,'#ce1522')+
        rect(184,63,20,15,1.7,'#9f0b17')+rect(184,64.6,18,12,1.2,'#ea2d31')+rect(184,66,17,10,1,'#c7161a');
    return face;
}

function ceiling(model) {
    const low = model==='low';
    const weather = model==='outdoor';
    const edge = weather ? 70.5 : 66;
    let plate=circle(0,0,87,'url(#red)')+circle(0,0,edge,'#ee4139')+circle(0,0,edge-1.1,'url(#red)');
    // Staggered, tangential slots run in concentric rings.
    for(let ring=0;ring<(weather ? 15 : 13);ring++){
        const r=28.5+ring*2.86;
        const n=Math.round(2*Math.PI*r/6.7);
        for(let k=0;k<n;k++){
            let angle=(k+(ring%2)*.5)*2*Math.PI/n;
            const x=r*Math.sin(angle), y=-r*Math.cos(angle);
            if (low ? Math.abs(x)<37 : Math.hypot(x,y-54)<6.5 || Math.hypot(x+15,y-35)<6) continue;
            // The standard sounder vents through a patch of the circular grille.
            const horn = model==='horn' && Math.hypot(x*.87,y+44)<(y<-53 ? 17 : 18);
            const open = horn || (weather && Math.hypot(x,y+47)<17.3);
            plate+=`<g transform="rotate(${angle*180/Math.PI}) translate(0 ${-r})">`+
                rect(-2.68,-.88,5.36,2.08,.93,'#fb6651')+rect(-2.68,-1.15,5.36,1.9,.92,'#8f1019')+
                rect(-2.44,-.6,4.88,open?1.63:1.27,.62,open?'#1c0b12':low?'#ac1620':'#de3133')+'</g>';
        }
    }
    if (low) {
        plate+=rect(-36,-74,72,148,9,'#aa1218')+rect(-34.7,-71,69.4,142,8,'url(#red)');
        for(let col=-7;col<=7;col++) {
            const x=col*4.02;
            for(let row=0;row<17;row++) {
                const y=-58.2+3.92*(Math.abs(col)%2)+row*7.84;
                if (y>64 || Math.hypot(x,y-6)<26.1 || Math.hypot(x,y-53)<7 || (y>60 && Math.abs(col)>4))continue;
                plate+=slot(x,y,5.17,Math.hypot(x,(y+39)*1.25)<23.9);
            }
        }
        plate+=port(-31.4,-50)+port(31.4,-50)+screw(0,53)+indicator(-14,36)+
            label(0,-62.7,4.4,'520 Hz','#ff6254')+label(0,-63.1,4.4,'520 Hz','#990f19');
    } else if (weather) {
        // Three fasteners with two access wells on the sloped shoulder.
        for (const x of [-67,67]) {
            plate+=circle(x,-38.5,6.1,'#fb6651')+circle(x,-39,6,'#730a11')+
                circle(x,-39.7,5.25,'#420810')+screw(x,-37.9);
        }
        plate+=screw(0,54)+indicator(-15,35);
    } else {
        plate+=port(-32,-56)+port(-4,-64)+screw(0,54)+indicator(-15,35);
    }
    let art = '<g transform="translate(60 60) scale(.66)">'+plate+'</g>';
    art += rect(179,9,68,26,0,'#d51d25')+label(213,29.1,20.5,'F I R E','#fff8ed',.411);
    if (weather) {
        // Side of the outdoor surface box, with a round knockout and cable tab.
        art+=rect(163,47,76,70,0,'url(#red)')+circle(201,73.5,13.7,'#f44239')+
             circle(201,73,13.1,'#8a1016')+circle(201,73.5,12.2,'#ce1522')+
             circle(201,73.5,10.7,'#8a1016')+circle(201,74,10,'#ce1522')+
             rect(222,47,13.6,13,1.5,'#8a1016')+rect(223.4,47,11,11.6,1,'#ea2d31')+
             rect(224.5,47,9,10,1,'#c7161a');
    }
    return art;
}

// Diffuse colors for the white moulding, its shadows, metal fasteners and red
// markings. Apply to housing paths only. The optic, LED and flash stay unchanged.
const whiteFinish = {
    '#fff6ec':'#bf0d1e', '#fff8ed':'#c90b20', '#d61924':'#f4f5f5', '#d51d25':'#f4f5f5',
    '#ec5551':'#ffffff', '#4f0b14':'#535354', '#9a111a':'#bfc3c5', '#1c0b12':'#17181a',
    '#e04a43':'#fafbfc', '#99101b':'#a9afaf', '#c31622':'#e4e7e9', '#ec4142':'#ffffff',
    '#ed534d':'#ffffff', '#96131b':'#adb1b2', '#45090f':'#37393c', '#d64342':'#d5dada',
    '#881019':'#a6abaf', '#8b1017':'#a3a7aa', '#590a15':'#61696d', '#a2413d':'#b4babb',
    '#463236':'#414446', '#f7604d':'#ffffff', '#790c12':'#a8adae', '#481016':'#565a5c',
    '#b85246':'#bcc2c2', '#381b1a':'#51555a', '#90141a':'#adb3b6', '#fa5340':'#ffffff',
    '#a30e16':'#b7bcbf', '#510a11':'#41444a', '#a00f19':'#b9bec0', '#850d12':'#b4b8b9',
    '#921117':'#bfc4c7', '#e32d30':'#ebeeef', '#a7111d':'#b2b7ba', '#f44239':'#ffffff',
    '#8a1016':'#b5b9bd', '#ce1522':'#ecedef', '#9f0b17':'#b3b9b9', '#ea2d31':'#fcfcfc',
    '#c7161a':'#e8ebed', '#ee4139':'#ffffff', '#fb6651':'#ffffff', '#8f1019':'#bec2c5',
    '#ac1620':'#d0d3d4', '#de3133':'#fbfcfc', '#aa1218':'#b7bbbc', '#ff6254':'#ffffff',
    '#990f19':'#959b9d', '#730a11':'#8e979b', '#420810':'#4f5559'
};
function atlas(art,white) {
    let plastic = art + rect(126,54,19,68,0,'#d61924') + letters;
    if (white) plastic = plastic.replaceAll('url(#red)','url(#white)')
            .replace(/#[a-f0-9]{6}/gi, hex => whiteFinish[hex] ?? hex);
    return plastic + `<g transform="translate(152 24)">${lens}</g>` +
        rect(127,127,130,130,0,'black')+circle(192,192,63,'url(#flare)')+rect(246,0,10,10,0,'white');
}
const icon = rect(0,0,158,158,24,"#301117") + '<g transform="translate(19 7)">' +
    rect(0,0,120,144,21,"#f12d32") + '<g transform="translate(8 6) scale(.864 .91)">' +
    rect(0,0,120,144,20,"#bf121c")+'<clipPath id="face"><rect x="20" y="10" width="80" height="124" rx="14"/></clipPath>'+
    '<g clip-path="url(#face)">'+front+'</g>'+circle(60,87.5,25,"#ab131c")+
    `<g transform="translate(60 87.5)">${lens}</g>`+
    `<g transform="translate(-126 -16)">${letters}</g><g transform="translate(-25 -16)">${letters}</g></g></g>`;
async function main() {
    const devices = [
        ['p2rled', 'p2wled', front, 1024],
        ['p2rled_lf', 'p2wled_lf', lowWall(), 1280],
        ['srled', 'swled', wall(false), 1024],
        ['p2grkled', 'p2gwkled', outdoor(), 1280],
        ['scrled', 'scwled', ceiling('strobe'), 1536],
        ['pc2rled', 'pc2wled', ceiling('horn'), 1536],
        ['pc2rkled', 'pc2wkled', ceiling('outdoor'), 1536],
        ['pc2rled_lf', 'pc2wled_lf', ceiling('low'), 1536]
    ];
    for (const [red,white,art,size] of devices) {
        await render(atlas(art,false),'0 0 256 256',size,`textures/entity/${red}.png`);
        await render(atlas(art,true),'0 0 256 256',size,`textures/entity/${white}.png`);
    }
    // The FST-951 face carries a small thermometer and +/- mark.
    const cover = rect(0,0,256,256,0,'#ffffff') + circle(112,112,28,'#f9fafb');
    const symbol = '<g transform="translate(112 112)" fill="#87898c">'+
        '<circle cy="-2.1" r="1.48"/><path d="M-1 -1.7V.45H1V-1.7Z"/>'+
        '<path d="M-.81 .25V2.35a.81 .81 0 0 0 1.62 0V.25M-1.35 .65h2.7M1.7 -.2H3M1.7 1.7H3M2.35 1.05v1.3" stroke="#87898c" stroke-width=".41" fill="none"/></g>';
    await render(cover+symbol,'0 0 256 256',1024,'textures/entity/fst_951.png');
    await render(cover,'0 0 256 256',256,'textures/entity/fsp_951.png');
    await render(icon,'0 0 158 158',128,'icon.png');
    for (const color of ['red','white']) {
        await render(rect(0,0,16,16,0,`url(#${color})`),'0 0 16 16',16,`textures/block/${color}_housing.png`);
    }
}
main().catch(e => { console.error(e); process.exitCode=1; });
