<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'

import down from "../../assets/images/point_down.svg"
import up from "../../assets/images/point_up.svg"
import left from "../../assets/images/point_left.svg"
import right from "../../assets/images/point_right.svg"
import bluGuy from "../../assets/images/blue_guy.svg"

const images = [down,up,left,right, bluGuy]

let stepIndex = ref(0)
let numb = ref(0)
let introTxt = ref('')
let imgStyle = ref({})
let txtimgStyle = ref({})
let mainCss = ref({})
const emit = defineEmits(['close'])

interface IntroStep {
    compId: string
    characterPos: string
    txt: string
}

const props = defineProps<{ steps: IntroStep[]}>()

/**
 *  |--Runs a singel step from the steps array--|
 * 
 *  First ensures that the content from the IntroStep div is displayed.
 *  Then fetches the html component based on Id (stated in the IntroStep interface),
 *  and uses the found component to define where the IntroStep div should be displayed.
 *  Finaly it sets img and text values based on set variables from the IntroStep interface.
 * 
 */
function runStep() {
        mainCss.value = {
            display: ''
        }
        let timeOut = 0
        let offsetX = 200
        let offsetY = 100

        const curSteps = props.steps[stepIndex.value]
        if(!curSteps)return

        const component = document.querySelector(curSteps.compId);
        if(!component) return
        
        if(window.innerWidth <= 700 || window.innerHeight <= 500) {
            component.scrollIntoView( {behavior: 'smooth', block: 'center'})
            timeOut = 300
            offsetX = 50
            offsetY = 50
        }

        setTimeout(() => {
            const componentStyle = component.getBoundingClientRect()

            imgStyle.value = {
                position: 'fixed',
                top: componentStyle.top + offsetY +'px',
                left: componentStyle.left + offsetX + 'px',
            }
            txtimgStyle.value = {
                position: 'fixed',
                top: componentStyle.top + offsetY +'px',
                left: componentStyle.left + offsetX + 'px',
            }

            switch(curSteps.characterPos) {
                case 'up':
                    numb.value = 1;
                    break;
                case 'left':
                numb.value = 2;
                break;
                case 'right':
                    numb.value = 3;
                    break;
                case 'down':
                    numb.value = 0;
                    break;
                default:
                    numb.value = 4
                    break;
            }
                

            introTxt.value = curSteps.txt
        }, timeOut)
        

        
    }


/**
 *  |--Lets the user change direction of character--|
 * 
 *  Handels eventlistner keydown, mostly for fun secret.
 * 
 *  @param e EventListner 'keydown'
 */
function handleKey(e : any) {
    switch(e.key) {
        case 'w':
            numb.value = 1;
            break;
        case 'a':
            numb.value = 2;
            break;
        case 'd':
            numb.value = 3;
            break;
        case 's':
            numb.value = 0;
            break;   
    }
}

/**
 *  |--Initializes runStep and sets stepIndex--|
 * 
 *  Increases stepIndex by one if steps lenght is larger,
 *  sets IntroStep to display none, step index to 0 and emits 'close'
 *  if step lenght is larger
 * 
 */
function addStep() {
    if(stepIndex.value < props.steps.length) {
        runStep()
        stepIndex.value++
    }else{
        mainCss.value = {
            display: 'none',
            PointerEvent: ''
        }
        stepIndex.value = 0
        emit('close')
    }
}

/**
 *  Stops the intro
 * 
 */
function clearSteps() {
    mainCss.value = {
            display: 'none',
            PointerEvent: ''
    }
    stepIndex.value = 0
    emit('close')
}

onMounted(() => {
    runStep()

    window.addEventListener('keydown', handleKey)
    window.addEventListener('click', addStep)
})
onBeforeUnmount( () => {
    window.removeEventListener('keydown', handleKey)
    window.removeEventListener('click', addStep)
})

</script>
<template>
    <div class="IntroStep" :style="mainCss" id="IntroStepId">
        <img id="guidPic" :src="images[numb]" :style="imgStyle"/>
        <div class="introTxt" :style="txtimgStyle"> {{ introTxt }}
            <button @click="clearSteps">Stopp meg</button>
        </div>
        
    </div>
</template>
<style scoped>


/* |---DESKTOP---| */

.introTxt {
    font-weight: bold;
    position: absolute;
    background-color: whitesmoke;
    border-radius: 20%;
    z-index: 102;
}
.introTxt button {
    background: transparent;
}
.IntroStep{
    position: fixed;
    z-index: 9999;
    top: 0;
    left: 0;
    width: 100vw;
    height: 100vh;
}
#guidPic{
    width: 150px;
    height: 150px;
    z-index: 100;
}
</style>